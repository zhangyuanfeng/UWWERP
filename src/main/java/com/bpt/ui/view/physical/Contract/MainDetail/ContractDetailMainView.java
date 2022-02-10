 package com.bpt.ui.view.physical.Contract.MainDetail;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.Timestamp;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.StringTokenizer;
import java.util.regex.Pattern;

import org.activiti.engine.FormService;
import org.activiti.engine.RepositoryService;
import org.activiti.engine.RuntimeService;
import org.activiti.engine.TaskService;
import org.activiti.engine.repository.ProcessDefinition;
import org.activiti.engine.task.Task;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Component;

import com.bpt.configuration.ApplicationConfiguration;
import com.bpt.entity.Commodity;
import com.bpt.entity.CommodityTypicalValue;
import com.bpt.entity.Company;
import com.bpt.entity.Contract;
import com.bpt.entity.ContractAmend;
import com.bpt.entity.ContractEventFile;
import com.bpt.entity.ContractInvoice;
import com.bpt.entity.ContractPayment;
import com.bpt.entity.ContractResourcePrice;
import com.bpt.entity.ContractResourcePriceAmend;
import com.bpt.entity.ContractShipmentEvent;
import com.bpt.entity.ContractStatus;
import com.bpt.entity.Contractresource;
import com.bpt.entity.ContractresourceAmend;
import com.bpt.entity.Item;
import com.bpt.entity.ItemGroup;
import com.bpt.entity.LCRequest;
import com.bpt.entity.Letterofcredit;
import com.bpt.entity.LongTermContract;
import com.bpt.entity.PriceIndex;
import com.bpt.entity.ResourceComponent;
import com.bpt.entity.ResourcePriceQp;
import com.bpt.entity.ResourcePriceQpAmend;
import com.bpt.entity.User;
import com.bpt.service.ActivityControlService;
import com.bpt.service.BLResourceMappingService;
import com.bpt.service.CommodityService;
import com.bpt.service.CommodityTypicalValueService;
import com.bpt.service.CompanyService;
import com.bpt.service.ContractAmendService;
import com.bpt.service.ContractCostPriceDetailService;
import com.bpt.service.ContractEventFileService;
import com.bpt.service.ContractInvoiceService;
import com.bpt.service.ContractPaymentService;
import com.bpt.service.ContractResourcePriceAmendService;
import com.bpt.service.ContractService;
import com.bpt.service.ContractShipmentEventService;
import com.bpt.service.ContractStatusService;
import com.bpt.service.ContractresourceAmendService;
import com.bpt.service.ContractresourcePriceForecastService;
import com.bpt.service.ContractresourcePriceService;
import com.bpt.service.ContractresourceService;
import com.bpt.service.FtpService;
import com.bpt.service.ItemService;
import com.bpt.service.LCRequestService;
import com.bpt.service.LCResourceService;
import com.bpt.service.LCService;
import com.bpt.service.LongTermContractService;
import com.bpt.service.PriceIndexService;
import com.bpt.service.ResourceComponentPenaltyService;
import com.bpt.service.ResourceComponentService;
import com.bpt.service.ResourcePriceQPService;
import com.bpt.service.ResourcePriceQpAmendService;
import com.bpt.service.UserMemeberService;
import com.bpt.service.UserService;
import com.bpt.ui.component.ConfirmButton;
import com.bpt.ui.component.ConfirmDialog;
import com.bpt.ui.component.ERPPanel;
import com.bpt.ui.component.ErpComboBox;
import com.bpt.ui.component.FilePreviewWindow;
import com.bpt.ui.view.message.EmailDataSourceHelper;
import com.bpt.ui.view.message.SendEmailWindow;
import com.bpt.ui.view.physical.Contract.ContractView;
import com.bpt.ui.view.physical.Contract.Cost.AddOtherCostWindow;
import com.bpt.ui.view.physical.Contract.Cost.ContractDetailCostView;
import com.bpt.ui.view.physical.Contract.amend.AmendContractEditWindow;
import com.bpt.util.FormatUtil;
import com.bpt.util.FtpFileReceiver;
import com.bpt.util.NotificationUtil;
import com.bpt.util.NumberUtils;
import com.bpt.util.ObjectUtils;
import com.bpt.util.StringUtils;
import com.constant.ContractStatusEnum;
import com.constant.ItemConstants;
import com.constant.ItemEnum;
import com.constant.StringConstants;
import com.vaadin.server.FileDownloader;
import com.vaadin.server.FontAwesome;
import com.vaadin.server.StreamResource;
import com.vaadin.server.StreamResource.StreamSource;
import com.vaadin.server.VaadinSession;
import com.vaadin.shared.ui.MarginInfo;
import com.vaadin.spring.annotation.UIScope;
import com.vaadin.ui.AbstractComponent;
import com.vaadin.ui.Alignment;
import com.vaadin.ui.Button;
import com.vaadin.ui.CustomComponent;
import com.vaadin.ui.GridLayout;
import com.vaadin.ui.Panel;
import com.vaadin.ui.TabSheet;
import com.vaadin.ui.UI;
import com.vaadin.ui.Window.CloseEvent;
import com.vaadin.ui.Window.CloseListener;
import com.vaadin.v7.data.Validator.InvalidValueException;
import com.vaadin.v7.data.util.BeanItemContainer;
import com.vaadin.v7.data.validator.RegexpValidator;
import com.vaadin.v7.data.validator.StringLengthValidator;
import com.vaadin.v7.shared.ui.label.ContentMode;
import com.vaadin.v7.ui.AbstractSelect.ItemCaptionMode;
import com.vaadin.v7.ui.CheckBox;
import com.vaadin.v7.ui.ComboBox;
import com.vaadin.v7.ui.DateField;
import com.vaadin.v7.ui.HorizontalLayout;
import com.vaadin.v7.ui.Label;
import com.vaadin.v7.ui.OptionGroup;
import com.vaadin.v7.ui.Table;
import com.vaadin.v7.ui.Table.ColumnGenerator;
import com.vaadin.v7.ui.TextArea;
import com.vaadin.v7.ui.TextField;
import com.vaadin.ui.Window;
import com.vaadin.v7.ui.Upload;
import com.vaadin.v7.ui.Upload.SucceededEvent;
import com.vaadin.v7.ui.Upload.SucceededListener;
import com.vaadin.v7.ui.VerticalLayout;

@SuppressWarnings("serial")
@Component
@UIScope
public class ContractDetailMainView extends CustomComponent {

	private VerticalLayout mainInfoLayout;

	private ApplicationContext context;

	private Contract contract;

	// Amend的合同
	private ContractAmend amendContract;

	// amend的操作服务类
	private ContractAmendService contractAmendService;

	private ContractService contractService;

	private ItemService itemService;

	private CompanyService companyService;

	private UserService userService;

	private TaskService taskService;

	private RuntimeService runtimeService;

	private ContractresourceService contractresourceService;

	private ContractresourceAmendService contractresourceAmendService;

	private ResourcePriceQPService resourcePriceQPService;

	private ContractresourcePriceService contractresourcePriceService;

	private ContractResourcePriceAmendService contractResourcePriceAmendService;

	private ResourcePriceQpAmendService resourcePriceQpAmendService;

	private ResourceComponentService resourceComponentService;

	private ResourceComponentPenaltyService resourceComponentPenaltyService;

	private ContractShipmentEventService contractShipmentEventService;

	private PriceIndexService priceComponentService;

	private ContractresourcePriceForecastService contractresourcePriceForecastService;

	private LongTermContractService longTermContractService;

	private BLResourceMappingService blResourceMappingService;

	private ContractCostPriceDetailService contractCostPriceDetailService;

	private LCRequestService lcRequestService;
	
	private LCResourceService lcResourceService;

	private LCService lcService;
	
	private VerticalLayout commodityLayout;

	private TabSheet resourceTabSheet;

	private HorizontalLayout operation;

	private Set<ContractEventFile> contractEventFileList = new HashSet<ContractEventFile>();

	private Label refName;
	private Label additionalRemarksLabel;
	private Label paymentTermsRemarksLabel;
	
	private Label signerLabel;
	private Label contractLanguageLabel;
	private Label applicableLawLabel;
	private Label arbitrationPlaceLabel;
	
	private Label signedDateLabel;
	private Label ciqDueDateLabel;
	private Label offerConfirmationDate;
	private Label createDate;
	private Label status;
	private Label updateBy;
	private Label offerCounterparty;
	private Label role;
	private Label contractDate;
	private Label contractType;
	private Label LongTermContract;
	private Label longTermContract;
	private Label counterparty;
	private Label scounterparty;
	private Label trader;
	private Label costCenter;
	private Button operationUser;
	private Label icounterparty;
	private Label broker;
	private Label counterpartyRef;
	private Label paymentTerm;
	private Label regardCounterparty;
	private Label paymentDueDate;
	private Button Edit;
	private Label Scounterparty;	
	private Label contractSignDueDate;
	private Label commissionRateLabel;

	private Label lcAgentLabel;
	
	private ConfirmButton amend;
	private ConfirmButton amendCancel;
	private ConfirmButton sendToPSUBtn;
	// 提交amend以后的合同
	private Button amendPost;
	private ConfirmButton Cancel;
	private Button ConSubmit;
	private ConfirmButton ConCancel;
	private Button Submit;
	private Button commAdd;
	private Button restoreSubmit;
	private ConfirmButton StatusSigned;
	private Button StatusFulfilled;
	private Button StatusClosed;
	private ConfirmButton cancelPost;
	private ConfirmButton reOpen;

	private ConfirmButton terminated;
	private ConfirmButton hedged;
	private Label SignerLabel;
	private Label ContractLanguageLabel;
	private Label ApplicableLawLabel;
	private Label ArbitrationPlaceLabel;
	//private Button addOtherCost;

	private Upload upload;
	private OptionGroup roleValue;
	private DateField contractDateValue;
	private ComboBox contractTypeValue;
	private ComboBox longTermContractValue;
	private ErpComboBox CounterpartyValue;
	private ErpComboBox ICounterpartyValue;
	private ErpComboBox SCounterpartyValue;
	private ComboBox TraderValue;
	private Label profitCenterLabel;
	private ComboBox OperationUserValue;
	private ErpComboBox BrokerValue;
	private TextField CounterpartyRefValue;
	private ComboBox PaymentTermsValue;
	private ComboBox regardCounterpartyValue;
	private ComboBox paymentDueDatePre;
	private TextField paymentDueDateTxt;
	private Label statusValue;
	private ErpComboBox offerCounterpartyValue;
	private DateField offerConfirmationDateValue;
	private DateField createDateValue;
	private DateField paymentDueDateDte;
	private TextField ciqDueDateValue;
	private TextArea paymentTermsRemarksValue;
	private DateField signedDateValue;
	// private TextArea strategyValue;
	private TextArea additionalRemarksValue;
	private Label PaymentDueDate;
	private DateField contractSignDueDateValue;
	
	private ErpComboBox lcAgentValue;

	private AddCommodityWindow addShipPartyWindow;
	private UserMemeberService userMemeberService;
	private BeanItemContainer<LongTermContract> longTermContractContainer;
	private Label signer;
	private TextField signerValue;
	
	private Label contractLanguage;
	private TextField contractLanguageValue;
	private Label applicableLaw;
	private TextField applicableLawValue;
	private Label arbitrationPlace;
	private TextField arbitrationPlaceValue;
	
	private Label oblReturnDateLabel;
	private TextField oblReturnDateValue;
	
	private TextField commissionRateValue;

	@Autowired
	private RepositoryService repositoryService;
	@Autowired
	private CommodityService commodityService;
	@Autowired
	private FormService formService;

	@Autowired
	private ContractStatusService contractStatusService;

	@Autowired
	private ContractInvoiceService contractInvoiceService;
	@Autowired
	private ContractPaymentService contractPaymentService;
	@Autowired
	private FtpService ftpService;

	private ActivityControlService acService;

	private EmailDataSourceHelper emailDataSourceHelper;
	// 主信息容器
	private ERPPanel mainInfoPanel;

	private ContractEventFileService contractEventFileService;
	private CommodityTypicalValueService commodityTypicalValueService;

	private BeanItemContainer contractEventFileContainer;

	private Table table;

	private ApplicationConfiguration applicationConfiguration;

	/**
	 * 判断附件是否可以修改
	 * 
	 * @param contractEventFile
	 * @return
	 */
	private boolean isEnableOfFileTable(ContractEventFile contractEventFile) {
		Item type = contractEventFile.getAttachmentType();
		if (type != null) {
			if (type.getId() == ItemConstants.ITWM_ATTACHMENT_Contract_Draft) {
				return false;
			}

			if (type.getId() == ItemConstants.ITWM_ATTACHMENT_Signed_Contract) {
				if (contract.getStatusId().equals(ContractStatusEnum.getInstance().Contract_Confirmed.getStatus())) {
					return true;
				} else {
					return false;
				}
			}
		}
		return true;
	}

	public ContractDetailMainView(@Autowired ApplicationContext context) {

		this.context = context;
		contract = new Contract();
		ftpService = context.getBean(FtpService.class);
		contractService = context.getBean(ContractService.class);
		itemService = context.getBean(ItemService.class);
		contractresourceService = context.getBean(ContractresourceService.class);
		resourcePriceQPService = context.getBean(ResourcePriceQPService.class);
		contractresourcePriceService = context.getBean(ContractresourcePriceService.class);
		resourceComponentService = context.getBean(ResourceComponentService.class);
		companyService = context.getBean(CompanyService.class);
		userService = context.getBean(UserService.class);
		userMemeberService = context.getBean(UserMemeberService.class);
		contractShipmentEventService = context.getBean(ContractShipmentEventService.class);
		contractEventFileService = context.getBean(ContractEventFileService.class);
		taskService = context.getBean(TaskService.class);
		runtimeService = context.getBean(RuntimeService.class);
		contractAmendService = context.getBean(ContractAmendService.class);
		contractresourceAmendService = context.getBean(ContractresourceAmendService.class);
		emailDataSourceHelper = context.getBean(EmailDataSourceHelper.class);
		contractResourcePriceAmendService = context.getBean(ContractResourcePriceAmendService.class);
		blResourceMappingService = context.getBean(BLResourceMappingService.class);
		resourcePriceQpAmendService = context.getBean(ResourcePriceQpAmendService.class);
		priceComponentService = context.getBean(PriceIndexService.class);
		contractInvoiceService = context.getBean(ContractInvoiceService.class);
		contractPaymentService = context.getBean(ContractPaymentService.class);
		resourceComponentPenaltyService = context.getBean(ResourceComponentPenaltyService.class);
		commodityTypicalValueService = context.getBean(CommodityTypicalValueService.class);
		longTermContractService = context.getBean(LongTermContractService.class);
		contractresourcePriceForecastService = context.getBean(ContractresourcePriceForecastService.class);
		acService = context.getBean(ActivityControlService.class);
		lcRequestService = context.getBean(LCRequestService.class);
		applicationConfiguration = context.getBean(ApplicationConfiguration.class);
		contractCostPriceDetailService = context.getBean(ContractCostPriceDetailService.class);
		commodityService = context.getBean(CommodityService.class);
		lcResourceService = context.getBean(LCResourceService.class);
		lcService = context.getBean(LCService.class);
		setCaption(StringConstants.Main);

		Panel panel = new Panel();
		panel.addStyleName("erp-p-0 erp-nobackground erp-noshadow erp-noborder");
		// 主布局
		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.setSizeFull();
		// mainLayout.setWidth("100%");
		mainLayout.addStyleName("erp-box-block erp-p-15");

		// 主信息布局
		mainInfoLayout = new VerticalLayout();
		// 初始化页面布局用Label显示
		buildMainInfo();
		mainInfoLayout.setWidth("100%");
		mainInfoLayout.setSpacing(true);
		mainLayout.addComponent(mainInfoLayout);

		operation = new HorizontalLayout();

		mainLayout.addComponent(operation);

		// 恢复合同
		restoreSubmit = new Button(StringConstants.Recover_Contract);
		restoreSubmit.addStyleName("erp-btn erp-primary");
		mainInfoPanel.addHeaderComponents(restoreSubmit);

		operation.setWidth("100%");

		// 右边的上传文件文件布局
		VerticalLayout rightlayout = new VerticalLayout();
		rightlayout.setSpacing(true);

		Label filename = new Label(StringConstants.Attachment_upload);

		FtpFileReceiver receiver = new FtpFileReceiver();

		upload = new Upload(null, receiver);
		upload.addStyleName("erp-primary");

		upload.setEnabled(false);

		/*
		 * ZCX 文件表格展示
		 */
		table = new Table();
		table.addStyleName("erp-table erp-table-striped");
		table.setWidth("100%");

		// 配置文件列表
		contractEventFileContainer = new BeanItemContainer<ContractEventFile>(ContractEventFile.class);
		table.setContainerDataSource(contractEventFileContainer);
		table.setColumnHeader("fileName", StringConstants.FILE_NAME);
		table.setColumnHeader("attachmentType", StringConstants.Attachment_Type);
		table.setColumnHeader("status", StringConstants.STATUS);
		table.setColumnHeader("upLoadUser", StringConstants.UpLoad_User);
		table.setColumnHeader("uploadTime", StringConstants.File_Upload_Time);
		table.setColumnHeader("actionDate", StringConstants.FILE_ACTION_DATE);
		table.setColumnHeader("action", StringConstants.ACTION);
		// 附件类型
		table.addGeneratedColumn("attachmentType", new ColumnGenerator() {
			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				ContractEventFile contractEventFile = (ContractEventFile) itemId;
				BeanItemContainer<Item> itemContainer = new BeanItemContainer<Item>(Item.class);
				itemContainer.addAll(updateTable());
				// 合同类型的下拉框
				ComboBox typeBox = new ComboBox();
				typeBox.setContainerDataSource(itemContainer);
				typeBox.setItemCaptionMode(ItemCaptionMode.PROPERTY);
				typeBox.setItemCaptionPropertyId("name");
				// 如果数据库该附件类型已存入，则取出
				typeBox.setValue(contractEventFile.getAttachmentType());
				// 附件类型为contract draft
				// 的不允许修改，防止操作员直接将draft改为sign(合同由comfirm转为sign时,必须有sign类型附件)
				typeBox.setEnabled(isEnableOfFileTable(contractEventFile));
				// ComboBox的值改变时间
				typeBox.addValueChangeListener(e -> {
					contractEventFile.setAttachmentType((Item) typeBox.getValue());
					saveFile(contractEventFile);
					
				});

				return typeBox;

			}
		});
		table.addGeneratedColumn("upLoadUser", new ColumnGenerator() {
			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				ContractEventFile contractEventFile = (ContractEventFile) itemId;
				if (contractEventFile.getUpLoadUser() == null)
					return null;
				return new Label(contractEventFile.getUpLoadUser().getUserid());
			}
		});

		table.addGeneratedColumn("actionDate", new ColumnGenerator() {
			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				ContractEventFile contractEventFile = (ContractEventFile) itemId;
				DateField actionDate = new DateField();
				actionDate.setValue(contractEventFile.getActionDate());
				actionDate.setEnabled(isEnableOfFileTable(contractEventFile));
				actionDate.addValueChangeListener((e) -> {
					contractEventFile.setActionDate(actionDate.getValue());
					saveFile(contractEventFile);
				});
				return actionDate;
			}
		});

		table.addGeneratedColumn("status", new ColumnGenerator() {
			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				ContractEventFile contractEventFile = (ContractEventFile) itemId;
				if (contractEventFile.getStatus() != null)
					return new Label(contractEventFile.getStatus().getName());
				return null;
			}
		});

		table.addGeneratedColumn("action", new ColumnGenerator() {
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
				Button switchValid = new Button();
				if (contractEventFile.getStatus().getId() == ItemEnum.getInstance().ATTACHMENT_STATUS_VALID.getId()) {
					switchValid.setCaption(StringConstants.TO_INVALID);
				} else if (contractEventFile.getStatus().getId() == ItemEnum.getInstance().ATTACHMENT_STATUS_INVALID
						.getId()) {
					switchValid.setCaption(StringConstants.TO_VALID);
				}

				switchValid.addClickListener((e) -> {
					if (contractEventFile.getStatus().getId() == ItemEnum.getInstance().ATTACHMENT_STATUS_VALID
							.getId()) {
						contractEventFile.setStatus(ItemEnum.getInstance().ATTACHMENT_STATUS_INVALID.getItem());

					} else if (contractEventFile.getStatus().getId() == ItemEnum.getInstance().ATTACHMENT_STATUS_INVALID
							.getId()) {
						contractEventFile.setStatus(ItemEnum.getInstance().ATTACHMENT_STATUS_VALID.getItem());
					}
					saveFile(contractEventFile);
					table.refreshRowCache();
				});

				

				operationLayout.addComponents(downloadButton, deleteBtn, switchValid);

				// 只有草稿或者拒绝的合同状态能够删除附件，其他时候只能下载
				if (contractEventFile.getContractShipmentEvent().getContract().getStatusId()
						.getId() == ItemConstants.CONTRACT_STATUS_ContractDraft
						|| contractEventFile.getContractShipmentEvent().getContract().getStatusId()
								.getId() == ItemConstants.CONTRACT_STATUS_ContractRejected) {
					deleteBtn.setVisible(true);
					switchValid.setVisible(false);
				} else {
					deleteBtn.setVisible(false);
					switchValid.setVisible(true);
				}

				if (contractEventFile.getContractShipmentEvent().getContract().getStatusId()
						.getId() == ItemConstants.CONTRACT_STATUS_ContractPosted) {
					deleteBtn.setVisible(false);
				}else {
					deleteBtn.setVisible(true);
					switchValid.setVisible(false);
				}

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

		table.setVisibleColumns("fileName", "attachmentType", "status", "upLoadUser", "uploadTime", "actionDate",
				"action");
		
		//
		HorizontalLayout fileActionLayout = new HorizontalLayout();		
		Button switchTable = new Button();
		switchTable.addStyleName("erp-btn erp-primary");
		switchTable.setCaption(table.isVisible()?"Hidden Attachment Table":"Show Attachment Table");
		switchTable.addClickListener((e)->{
			table.setVisible(!table.isVisible());
			switchTable.setCaption(table.isVisible()?"Hidden Attachment Table":"Show Attachment Table");
		});
		
		fileActionLayout.addComponents(upload, switchTable);

		rightlayout.addComponents(filename, upload, table);

		// 点击上传
		upload.addSucceededListener(new SucceededListener() {
			@Override
			public void uploadSucceeded(SucceededEvent event) {
				// create object
				ContractEventFile contractEventFile = new ContractEventFile();
				contractEventFile.setFileName(receiver.getOldName());
				contractEventFile.setFileLocation(receiver.getNewName());
				contractEventFile.setUploadTime(new Date());
				contractEventFile.setEventLinkType("Contract");
				contractEventFile.setUpLoadUser(getCurrentUser());
				contractEventFile.setEventLinkId(contract.getId());
				if (!contractEventFile.getFileName().equals("") && contractEventFile.getFileName() != null) {

					try {
						ftpService.storeFile("EventFile", receiver.getNewName(),
								new ByteArrayInputStream(receiver.getFos().toByteArray()));
						
						Item contractEvent = new Item();
						contractEvent.setId(ItemConstants.ITEM_CONTRACT);

						ContractShipmentEvent contractShipEvent = contractShipmentEventService
								.findByContractAndEventId(contract, contractEvent);
						contractEventFile.setContractShipmentEvent(contractShipEvent);
						contractEventFileList.clear();
						contractEventFileList.add(contractEventFile);
						contractShipmentEventService.save(contractShipEvent, contractEventFileList);
						contractEventFileContainer.removeAllItems();
						contractEventFileList.clear();
						contractEventFileList = contractEventFileService.findByContractShipmentEvent(contractShipEvent);
						contractEventFileContainer.addAll(contractEventFileList);
						table.setPageLength(table.getItemIds().size());
					} catch (Exception e) {
						NotificationUtil.error(e.getMessage());
					}
					
				} else {
					NotificationUtil.error("Please select the correct file upload ");
				}

			}
		});

		mainLayout.addComponent(rightlayout);

		/*
		 * Edit = new Button("Edit"); Edit.addStyleName("erp-btn erp-primary");
		 * //operation.addComponent(Edit); //operation.setComponentAlignment(Edit,
		 * Alignment.MIDDLE_LEFT);
		 * 
		 * Edit.addClickListener(e -> { buildEditMainInfo(); });
		 */

		// 主信息布局
		commodityLayout = new VerticalLayout();
		commodityLayout.setWidth("100%");
		commodityLayout.setMargin(new MarginInfo(true, false, false, false));
		commodityLayout.setSpacing(true);
		mainLayout.addComponent(commodityLayout);

		// 资源TabSheet
		resourceTabSheet = new TabSheet();
		resourceTabSheet.setWidth("100%");
		resourceTabSheet.addStyleName("erp-tabs2");
		commodityLayout.addComponent(resourceTabSheet);

		VerticalLayout footLayout = new VerticalLayout();
		footLayout.setWidth("100%");
		footLayout.setHeight("5%");

		// 编辑主信息
		Edit = new Button(StringConstants.EDIT_CONTRACT);
		Edit.addStyleName("erp-btn erp-primary");
		// operation.addComponent(Edit);
		// operation.setComponentAlignment(Edit, Alignment.MIDDLE_LEFT);
		mainInfoPanel.addHeaderComponents(Edit);

		// Amend主信息
		amend = new ConfirmButton(StringConstants.Amend_Contract_Detail, StringConstants.CONFIRM_AMEND);
		amend.addStyleName("erp-btn erp-primary");
		mainInfoPanel.addHeaderComponents(amend);

		amendCancel = new ConfirmButton(StringConstants.Amend_Cancel, StringConstants.CONFIRM_CANCEL);
		amendCancel.addStyleName("erp-btn erp-primary");
		mainInfoPanel.addHeaderComponents(amendCancel);

		// Amend合同提交审批
		amendPost = new Button("Amend Post");
		amendPost.addStyleName("erp-btn erp-primary");
		mainInfoPanel.addHeaderComponents(amendPost);

		// 提交主信息
		ConSubmit = new Button(StringConstants.SUBMIT_CONTRACT);
		ConSubmit.addStyleName("erp-btn erp-primary");
		// operation.addComponent(ConSubmit);
		// operation.setComponentAlignment(ConSubmit, Alignment.MIDDLE_CENTER);
		mainInfoPanel.addHeaderComponents(ConSubmit);

		ConCancel = new ConfirmButton(StringConstants.Contract_Cancel, StringConstants.CONFIRM_CANCEL);
		ConCancel.addStyleName("erp-btn erp-primary");
		mainInfoPanel.addHeaderComponents(ConCancel);

		cancelPost = new ConfirmButton(StringConstants.Cancel_Post, StringConstants.CONFIRM_CANCEL);
		cancelPost.addStyleName("erp-btn erp-primary");
		mainInfoPanel.addHeaderComponents(cancelPost);

		StatusSigned = new ConfirmButton(StringConstants.Contract_Sign, StringConstants.CONFIRM_SIGNED);
		StatusSigned.addStyleName("erp-btn erp-primary");
		mainInfoPanel.addHeaderComponents(StatusSigned);

		StatusFulfilled = new Button(StringConstants.Contract_Deliver);
		StatusFulfilled.setStyleName("erp-btn erp-primary");
		mainInfoPanel.addHeaderComponents(StatusFulfilled);

		StatusClosed = new Button(StringConstants.Contract_Close);
		StatusClosed.setStyleName("erp-btn erp-primary");
		mainInfoPanel.addHeaderComponents(StatusClosed);

		// Terminated主信息
		terminated = new ConfirmButton(StringConstants.Contract_Terminate, StringConstants.CONFIRM_TERMINATE);
		terminated.addStyleName("erp-btn erp-primary");
		mainInfoPanel.addHeaderComponents(terminated);

		// Hedged主信息
		hedged = new ConfirmButton(StringConstants.Contract_Hedge, StringConstants.CONFIRM_HEDGE);
		hedged.addStyleName("erp-btn erp-primary");
		mainInfoPanel.addHeaderComponents(hedged);

		// SendToPsu信息

		sendToPSUBtn = new ConfirmButton(StringConstants.SEND_TO_PSU, StringConstants.CONFIRM_SEND_TO_PSU);
		sendToPSUBtn.addStyleName("erp-btn erp-primary");
		mainInfoPanel.addHeaderComponents(sendToPSUBtn);
		
		// reopen
		reOpen = new ConfirmButton(StringConstants.RE_OPEN, StringConstants.CONFIRM_RE_OPEN);
		reOpen.addStyleName("erp-btn erp-primary");
		mainInfoPanel.addHeaderComponents(reOpen);
		
		sendToPSUBtn.addClickListener((e) -> {
			try {
				contractService.sendToPSU(contract);
				NotificationUtil.success("Send successfully");
			} catch (Exception e1) {
				NotificationUtil.error("Send unsuccessfully");
			}
		});

		Edit.addClickListener(e -> {
			buildEditMainInfo();
		});

		// Amend操作处理为标准的修改按钮
		amend.addClickListener(e -> {
			// 把当前合同的状态修改 Amend 状态
			contactAmend();
		});

		amendCancel.addClickListener(e -> {
			contactAmendCancel();
		});

		cancelPost.addClickListener(e -> {
			contactPostCancel();
		});
		
		reOpen.addClickListener((e)->{
			//将close状态的合同重新打开
			if(contract.getStatusId().equals(ContractStatusEnum.getInstance().Contract_Closed.getStatus())) {
				contract.setUpdateBy(getCurrentUser());
				contract.setUpdateTime(new Date());
				contract.setStatusId(ContractStatusEnum.getInstance().Contract_Delivered.getStatus());
				contractService.save(contract);
				
				UI.getCurrent().getNavigator().navigateTo(ContractView.CONTRACT_VIEW);
				ContractView view = (ContractView) UI.getCurrent().getNavigator().getCurrentView();
				view.updateData(contract.getStatusId());
			}else {
				NotificationUtil.error("Contract Status is not the closed!");
			}
			
		});

		// amendPost操作处理 启动审批流程

		amendPost.addClickListener(e -> {

			contract.setUpdateBy(getCurrentUser());
			contract.setUpdateTime(new Date());
			contractService.save(contract);

			String ContractAmend;
			
			if(checkUpdate()) {
				ContractAmend = acService.findByTeamIdAndProcessName(contract.getProfitCenter(), "ContractUpdate");
			}else {
				
				ContractAmend = acService.findByTeamIdAndProcessName(contract.getProfitCenter(), "ContractAmend");
			}

			if (contract.getStatusId().getId() == ItemConstants.CONTRACT_STATUS_ContractAmend) {
				ProcessDefinition processDefintition = repositoryService.createProcessDefinitionQuery()
						.processDefinitionKey(ContractAmend).latestVersion().singleResult();

				Map<String, String> variables = new HashMap<String, String>();
				variables.put("costCenter", contract.getCostCenter().getCostCenterCode());
				variables.put("eventType", "Contract");
				variables.put("eventAction", "Submit");
				variables.put("eventUser", getCurrentUser().getUserid());
				variables.put("eventId", new Integer(contract.getId()).toString());

				formService.submitStartFormData(processDefintition.getId(), variables);
			}

			if (contract.getStatusId().getId() == ItemConstants.CONTRACT_STATUS_ContractAmendReject) {
				List<Task> taskList = taskService.createTaskQuery().processVariableValueEquals("eventType", "Contract")
						.processVariableValueEquals("eventId", new Integer(contract.getId()).toString()).list();
				for (Task task : taskList) {
					Map<String, String> processInsteanceVariables = new HashMap<>();
					processInsteanceVariables.put("RejectedAction", "ReSubmit");
					taskService.setVariables(task.getId(), processInsteanceVariables);
					taskService.setAssignee(task.getId(), getCurrentUser().getUserid());
					taskService.complete(task.getId());
				}
			}

			UI.getCurrent().getNavigator().navigateTo(ContractView.CONTRACT_VIEW);
			ContractView view = (ContractView) UI.getCurrent().getNavigator().getCurrentView();
			ContractStatus cs = new ContractStatus();
			cs.setStatusName("Contract Amend Posted");
			view.updateData(cs);
		});

		StatusSigned.addClickListener(e -> {
			// 判断是否有上传sign类型的合同文件
			ContractEventFile signedontractEventFile = null;
			for (ContractEventFile contractEventFile : contractEventFileList) {
				if (contractEventFile.getAttachmentType() != null && contractEventFile.getAttachmentType()
						.getId() == ItemConstants.ITWM_ATTACHMENT_Signed_Contract) {
					signedontractEventFile = contractEventFile;
					break;
				}
			}
			if (signedontractEventFile == null) {
				NotificationUtil.error("Upload attachments must have a Signed Contract type.");
				return;
			}
			if (signedontractEventFile.getActionDate() == null) {
				NotificationUtil.error("The Signed Docs need the Action Date.");
				return;
			}
			Date signedDate = signedontractEventFile.getActionDate();
			SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
			String info = "This action will modity the Signed Date of Contract to : " + dateFormat.format(signedDate);
			ConfirmDialog.confirm(info, () -> {
				ContractStatus status = contractStatusService.findById(ItemConstants.CONTRACT_STATUS_ContractSigned);
				contract.setStatusId(status);
				contract.setUpdateBy(getCurrentUser());
				contract.setUpdateTime(new Date());
				contract.setSignedDate(signedDate);
				contractService.save(contract);

				UI.getCurrent().getNavigator().navigateTo(ContractView.CONTRACT_VIEW);
				ContractView view = (ContractView) UI.getCurrent().getNavigator().getCurrentView();
				view.updateData(status);
			});

		});

		StatusFulfilled.addClickListener(e -> {
			ContractStatus cs = contractStatusService.findById(ItemConstants.CONTRACT_STATUS_ContractFulfill);
			contract.setStatusId(cs);
			contract.setUpdateBy(getCurrentUser());
			contract.setUpdateTime(new Date());
			contractService.save(contract);

			UI.getCurrent().getNavigator().navigateTo(ContractView.CONTRACT_VIEW);
			ContractView view = (ContractView) UI.getCurrent().getNavigator().getCurrentView();
			view.updateData(cs);
		});

		StatusClosed.addClickListener(e -> {
			String invoiceMsg = "";
			String paymentMsg = "";

			List<ContractInvoice> invoiceList = contractInvoiceService.findByContract(contract);
			if (!ObjectUtils.isEmpty(invoiceList)) {

				for (ContractInvoice contractInvoice : invoiceList) {

					if (contractInvoice.getInvoiceStatusId() != null && (contractInvoice.getInvoiceStatusId()
							.getId() == ItemConstants.ITEM_INVOICE_CANCEL
							|| contractInvoice.getInvoiceStatusId().getId() == ItemConstants.ITEM_INVOICE_COMPLETED)) {
						continue;
					} else {
						invoiceMsg = "Some of invoices related to the Contract have not been canceled or have not been completed and can not be closed.";
						break;
					}
				}
			}

			List<ContractPayment> paymentList = contractPaymentService.findByContract(contract);
			if (!ObjectUtils.isEmpty(paymentList)) {
				for (ContractPayment contractPayment : paymentList) {

					if (contractPayment.getPaymentStatus() != null && (contractPayment.getPaymentStatus()
							.getId() == ItemConstants.ITEM_PAYMENT_CANCEL
							|| contractPayment.getPaymentStatus().getId() == ItemConstants.ITEM_PAYMENT_COMPLETED)) {
						continue;
					} else {
						paymentMsg = "Some of payments related to the Contract have not been canceled or have not been completed and can not be closed.";

						break;
					}
				}
			}

			if (!invoiceMsg.equals("") || !paymentMsg.equals("")) {
				if (!invoiceMsg.equals("") && !paymentMsg.equals("")) {
					NotificationUtil.error(
							"Some of payments and invoices related to the Contract have not been canceled or have not been completed and can not be closed.");
				} else {
					if (!invoiceMsg.equals("")) {
						NotificationUtil.error(invoiceMsg);
					}

					if (!paymentMsg.equals("")) {
						NotificationUtil.error(paymentMsg);
					}
				}

				return;
			}

			ContractStatus cs = contractStatusService.findById(ItemConstants.CONTRACT_STATUS_ContractClose);
			contract.setStatusId(cs);
			contract.setUpdateBy(getCurrentUser());
			contract.setUpdateTime(new Date());
			contractService.save(contract);

			UI.getCurrent().getNavigator().navigateTo(ContractView.CONTRACT_VIEW);
			ContractView view = (ContractView) UI.getCurrent().getNavigator().getCurrentView();
			view.updateData(cs);
		});

		ConCancel.addClickListener(e -> {
			contactCancel();
		});

		ConSubmit.addClickListener(e -> {

			List<Contractresource> resources = contractresourceService.findByContract(contract);
			if (resources.size() == 0) {
				NotificationUtil.error("The Contract has no resources.");
				return;
			}

			if (!checkPrice())
				return;

			if (contractType.getValue() == null) {
				NotificationUtil.error("Contract Type can not be null.");
				return;
			}

			if (paymentTerm.getValue() == null) {
				NotificationUtil.error("Payment Terms can not be null.");
				return;
			}
			
			if ((contract.getCounterpartyRef() == null) && (contract.getRegardCounterpartyId()!=null && 
					(contract.getRegardCounterpartyId().getCompanyName().contains("力拓")||contract.getRegardCounterpartyId().getCompanyName().contains("BHP")))) {
				NotificationUtil.error("Counterparty Ref Value can not be null when regards as 力拓 or BHP ");
				return;
			}
			
			// 判断资源是否有必填项未填
			if (!checkResource(contract)) {
				return;
			}
			/*
			 * ZCX 提交前判断附件 1.如果当前合同的状态为草稿状态那么上传附件后才能提交， 2.上传的附件最少要有一个的类型为 Contract Draft类型
			 */
			int count = 0;
			if (contract.getStatusId().getId() == ItemConstants.CONTRACT_STATUS_ContractDraft) {
				if (contractEventFileList.size() < 1) {
					// 提示
					NotificationUtil.error("Please upload attachment.");
					return;
				}
				for (ContractEventFile contractEventFile : contractEventFileList) {
					if (contractEventFile.getAttachmentType() != null && contractEventFile.getAttachmentType()
							.getId() == ItemConstants.ITWM_ATTACHMENT_Contract_Draft) {
						count = count + 1;
					}
				}
				if (count < 1) {
					NotificationUtil.error("Upload attachments must have a Contract Draft type.");
					return;
				}

			}

			Contract oldContract = contractService.findById(contract.getId());
			if (oldContract.getStatusId().getId() != contract.getStatusId().getId()) {
				NotificationUtil.error("Somebody has change the contract status Already. Pls Refresh and Check");
				return;
			}
			/*
			 * ZCX 出口合同提交审批的时候，需要去查找进口合同CounterParty的报船的Event，如果有的话， 复制内容创建一个出口合同的报船Event
			 */
			if (contract.getRoleId().getId() == ItemConstants.ITEM_ROLE_SELLER) { // 出口
				// 报船
				Item item = itemService.findById(ItemConstants.ITEM_VESSEL_NOMINATION);
				List<Contractresource> contractResourcelist = contractresourceService.findByContract(contract);
				for (Contractresource contractResource : contractResourcelist) {
					// 查询已经存在相同对手 且意向相反的合同
					if (contractResource.getCounterpartyResource() == null) {
						continue;
					}

					List<ContractShipmentEvent> contractShipmentEvents = contractShipmentEventService
							.findByContractresourceAndEventId(contractResource.getCounterpartyResource(), item);
					if (contractShipmentEvents.size() == 0) {
						continue;
					}
					// 查出对手方的Event
					ContractShipmentEvent counterpartyEvent = contractShipmentEvents.get(0);
					if (counterpartyEvent == null) {
						continue;
					}

					// 当前合同资源的Event
					ContractShipmentEvent event = new ContractShipmentEvent();
					List<ContractShipmentEvent> events = contractShipmentEventService
							.findByContractresourceAndEventId(contractResource, item);
					if (events.size() != 0) {
						event = events.get(0);
					}
					event.setContract(contract);
					event.setContractresource(contractResource);
					event.setEventId(counterpartyEvent.getEventId());
					event.setEventName(counterpartyEvent.getEventName());
					event.setEventTime(new Date());
					event.setUpdatedTime(new Timestamp(new Date().getTime()));
					event.setUpdatedBy(getCurrentUser());
					event.setVessel(counterpartyEvent.getVessel());
					event.setDemurrageRate(counterpartyEvent.getDemurrageRate());
					event.setInsuredAmount(counterpartyEvent.getInsuredAmount());
					event.setInsuranceCover(counterpartyEvent.getInsuranceCover());
					event.setUponObl(counterpartyEvent.getUponObl());

					contractShipmentEventService.save(event);

				}
			}

			contract.setUpdateBy(getCurrentUser());
			contract.setUpdateTime(new Date());
			contractService.save(contract);

			List<Company> companyList = new ArrayList<>();
			for (String c : applicationConfiguration.getEquivalentIntLe()) {
				companyList.add(companyService.findByCodeAndCompanyType(c,ItemEnum.getInstance().COMPANY_TYPE_COMMERCIAL_TRADER.getItem()));
			}

			String ContractConfirm = acService.findByTeamIdAndProcessName(contract.getProfitCenter(),
					"ContractConfirm");
			String RGLContractConfirm = acService.findByTeamIdAndProcessName(contract.getProfitCenter(),
					"RGLContractConfirm");

			if (contract.getStatusId().getId() == ItemConstants.CONTRACT_STATUS_ContractDraft) {
				ProcessDefinition processDefintition;

				if (companyList.contains(contract.getCounterpartyId()) && contract.getRoleId().getId().intValue() == ItemEnum.getInstance().CONTRACT_ROLE_SELLER.getId()) {
					processDefintition = repositoryService.createProcessDefinitionQuery()
							.processDefinitionKey(RGLContractConfirm).latestVersion().singleResult();
				} else {
					processDefintition = repositoryService.createProcessDefinitionQuery()
							.processDefinitionKey(ContractConfirm).latestVersion().singleResult();
				}

				Map<String, String> variables = new HashMap<String, String>();
				variables.put("costCenter", contract.getCostCenter().getCostCenterCode());
				variables.put("eventType", "Contract");
				variables.put("eventAction", "Submit");
				variables.put("eventUser", getCurrentUser().getUserid());
				variables.put("eventId", new Integer(contract.getId()).toString());

				formService.submitStartFormData(processDefintition.getId(), variables);

				UI.getCurrent().getNavigator().navigateTo(ContractView.CONTRACT_VIEW);
				ContractView view = (ContractView) UI.getCurrent().getNavigator().getCurrentView();
				ContractStatus cs = new ContractStatus();
				cs.setStatusName("Contract Posted");
				view.updateData(cs);
			}

			if (contract.getStatusId().getId() == ItemConstants.CONTRACT_STATUS_ContractRejected) {

				List<Task> taskList;
				if (companyList.contains(contract.getCounterpartyId())) {
					taskList = taskService.createTaskQuery().processVariableValueEquals("eventType", "Contract")
							.processDefinitionKey(RGLContractConfirm)
							.processVariableValueEquals("eventId", new Integer(contract.getId()).toString()).list();
				} else {
					taskList = taskService.createTaskQuery().processVariableValueEquals("eventType", "Contract")
							.processDefinitionKey(ContractConfirm)
							.processVariableValueEquals("eventId", new Integer(contract.getId()).toString()).list();
				}
				if(taskList.size() > 0) {
					for (Task task : taskList) {
						Map<String, String> processInsteanceVariables = new HashMap<>();
						processInsteanceVariables.put("RejectedAction", "ReSubmit");
						taskService.setVariables(task.getId(), processInsteanceVariables);
						taskService.setAssignee(task.getId(), getCurrentUser().getUserid());
						taskService.complete(task.getId());
					}
				}else {
					
					ProcessDefinition processDefintition;
					
					if (companyList.contains(contract.getCounterpartyId())) {
						processDefintition = repositoryService.createProcessDefinitionQuery()
								.processDefinitionKey(RGLContractConfirm).latestVersion().singleResult();
					} else {
						processDefintition = repositoryService.createProcessDefinitionQuery()
								.processDefinitionKey(ContractConfirm).latestVersion().singleResult();
					}

					Map<String, String> variables = new HashMap<String, String>();
					variables.put("costCenter", contract.getCostCenter().getCostCenterCode());
					variables.put("eventType", "Contract");
					variables.put("eventAction", "Submit");
					variables.put("eventUser", getCurrentUser().getUserid());
					variables.put("eventId", new Integer(contract.getId()).toString());

					formService.submitStartFormData(processDefintition.getId(), variables);
				}

				UI.getCurrent().getNavigator().navigateTo(ContractView.CONTRACT_VIEW);
				ContractView view = (ContractView) UI.getCurrent().getNavigator().getCurrentView();
				ContractStatus cs = new ContractStatus();
				cs.setStatusName("Contract Posted");
				view.updateData(cs);
			}

		});

		terminated.addClickListener(e -> {
			ContactTerminateMessagBox();
		});

		hedged.addClickListener(e -> {
			ContactHedgeMessagBox();
		});

		// 添加商品
		commAdd = new Button(StringConstants.ADD_COMMODITY);
		commAdd.addStyleName("erp-btn erp-primary");
		commAdd.addClickListener(e -> {
			addShipPartyWindow = new AddCommodityWindow(context);
			Contractresource resourceItem = new Contractresource();
			addShipPartyWindow.setWidth("1000");
			resourceItem.setContract(contract);
			resourceItem.setQuantity(new BigDecimal("0"));
			resourceItem.setTolerancePlus(new BigDecimal("10.0"));
			resourceItem.setToleranceMinus(new BigDecimal("10.0"));
			addShipPartyWindow.initNewData(resourceItem);
			UI.getCurrent().addWindow(addShipPartyWindow);
		});
		mainInfoPanel.addBottomComponents(commAdd, "left");

		// mainLayout.addComponent(commAdd);
		// mainInfoPanel.addBottomComponents(commAdd, "left");

		mainLayout.addComponent(footLayout);
		mainLayout.setSizeFull();
		panel.setSizeFull();
		panel.setContent(mainLayout);

		setCompositionRoot(panel);
	}

	private boolean checkUpdate() {
		boolean isUpdate = true;
		
		if(amendContract.getCounterpartyId().getId().intValue()!=contract.getCounterpartyId().getId().intValue()||
		   amendContract.getShipCounterpartyId().getId().intValue()!=contract.getShipCounterpartyId().getId().intValue()||
		   amendContract.getInvoiceCounterpartyId().getId().intValue()!=contract.getInvoiceCounterpartyId().getId().intValue()) {
			isUpdate = false;
			return isUpdate;
		}
		
		List<ContractresourceAmend> resourceAmendList = contractresourceAmendService.findByContractId(amendContract);
												
		for(ContractresourceAmend resourceAmend:resourceAmendList) {
			List<Contractresource> resourceList = contractresourceService.findByContractAndResourceRef(contract.getId(), resourceAmend.getResourceRef());
			
			if(resourceList.size() == 0) {
				isUpdate = false;
				return isUpdate;
			}
			
			Contractresource resource = resourceList.get(0);
			
			List<ContractResourcePriceAmend> priceAmendList = contractResourcePriceAmendService.findByResourceId(resourceAmend.getId());
			List<ContractResourcePrice> priceList = contractresourcePriceService.findByContractRresource(resource);
			
			if(priceList.size()!=priceAmendList.size()) {
				isUpdate = false;
				return isUpdate;
			}
			
			for(ContractResourcePrice price:priceList) {
				boolean hasSame = false;
				for(ContractResourcePriceAmend priceAmend:priceAmendList) {
					if(!priceAmend.getComponentDetail().equalsIgnoreCase(price.getComponentDetail())) {
						continue;
					}else {
						List<ResourcePriceQpAmend> qpAmendList = resourcePriceQpAmendService.findByPriceId(priceAmend.getId());
						for(ResourcePriceQpAmend qpAmend:qpAmendList) {
							ResourcePriceQp qp = resourcePriceQPService.findByContractResourcePriceAndPriceIndexName(price, qpAmend.getPriceIndexName());
							if(qp==null) {
								isUpdate = false;
								return isUpdate;
							}else {
								if(!qp.amendEqual(qpAmend)) {
									isUpdate = false;
									return isUpdate;
								}
							}
						}
						hasSame = true;
						break;
					}
				}
				if(!hasSame) {
					isUpdate = false;
					return isUpdate;
				}
			}
		}
			
		return isUpdate;
	}

	/**
	 * 保存附件
	 * @param contractEventFile
	 */
	private void saveFile(ContractEventFile contractEventFile) {			
		contractEventFileService.save(contractEventFile);
		
		//如果状态为Confirm的合同的某个附件的类型为Singed Contract，并且状态为Valid和Action Date不为空，则将Contract的状态调整为Signed
		if(contract.getStatusId().equals(ContractStatusEnum.getInstance().Contract_Confirmed.getStatus())
				&& contractEventFile.getAttachmentType()!=null&&contractEventFile.getAttachmentType().equals(ItemEnum.getInstance().ATTACHMENT_TYPE_CONTRACT_SIGNED.getItem())
				&& !ObjectUtils.isEmpty(contractEventFile.getActionDate()) 
				&& contractEventFile.getStatus().equals(ItemEnum.getInstance().ATTACHMENT_STATUS_VALID.getItem())){
			
			contract.setStatusId(ContractStatusEnum.getInstance().Contract_Signed.getStatus());
			contract.setSignedDate(contractEventFile.getActionDate());
			contractService.save(contract);
			
			//refresh ui			
			buildMainInfo();
			initDate(contract);
		}else if(contract.getRoleId().getId().intValue() == 2 && contractEventFile.getAttachmentType()!=null&&contractEventFile.getAttachmentType().equals(ItemEnum.getInstance().ATTACHMENT_TYPE_PRESENTED_DOCS.getItem())
				&& !ObjectUtils.isEmpty(contractEventFile.getActionDate())) {
			List<Letterofcredit>  lcList = lcResourceService.findLCByContract(contract);
			for(Letterofcredit lc:lcList) {
				lc.setDocReciveDate(contractEventFile.getActionDate());
				lcService.save(lc);
			}
		}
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

	private void contactAmend() {

		ContractStatus status = contractStatusService.findById(ItemConstants.CONTRACT_STATUS_ContractAmend);
		ContractAmend contractAmend = new ContractAmend();
		BeanUtils.copyProperties(contract, contractAmend, "id");
		contractAmend.setContract(contract);
		Integer version = contractAmendService.findMaxVersion(contract);
		if (version == null) {
			version = new Integer(1);
		} else {
			version = new Integer(version.intValue() + 1);
		}
		contractAmend.setVersion(version);
		contractAmendService.save(contractAmend);
		contract.setStatusId(status);
		contractService.save(contract);

		List<Contractresource> contractresourceList = contractresourceService.findByContract(contract);
		for (Contractresource contractresource : contractresourceList) {
			ContractresourceAmend contractresourceAmend = new ContractresourceAmend();
			BeanUtils.copyProperties(contractresource, contractresourceAmend, "id");
			contractresourceAmend.setContractAmend(contractAmend);
			contractresourceAmendService.save(contractresourceAmend);

			List<ContractResourcePrice> contractResourcePriceList = contractresourcePriceService
					.findByContractRresource(contractresource);
			for (ContractResourcePrice contractResourcePrice : contractResourcePriceList) {
				ContractResourcePriceAmend contractResourcePriceAmend = new ContractResourcePriceAmend();
				BeanUtils.copyProperties(contractResourcePrice, contractResourcePriceAmend, "id");
				contractResourcePriceAmend.setContractResourceAmend(contractresourceAmend);
				contractResourcePriceAmendService.save(contractResourcePriceAmend);

				List<ResourcePriceQp> resourcePriceQpList = resourcePriceQPService
						.findByContractResourcePrice(contractResourcePrice);
				for (ResourcePriceQp resourcePriceQp : resourcePriceQpList) {
					ResourcePriceQpAmend resourcePriceQpAmend = new ResourcePriceQpAmend();
					BeanUtils.copyProperties(resourcePriceQp, resourcePriceQpAmend, "id");
					resourcePriceQpAmend.setContractresourcePriceId(contractResourcePriceAmend.getId());
					resourcePriceQpAmendService.save(resourcePriceQpAmend);
				}
			}
		}

		buildEditMainInfo();
	}

	/**
	 * 合同只有在草稿状态（未开启审批流），被拒绝状态（有审批流但走到拒绝环节了）
	 */
	public void contactCancel() {
		String invoiceMsg = "";
		String paymentMsg = "";

		List<ContractInvoice> invoiceList = contractInvoiceService.findByContract(contract);
		if (!ObjectUtils.isEmpty(invoiceList)) {

			for (ContractInvoice contractInvoice : invoiceList) {

				if (contractInvoice.getInvoiceStatusId() != null && contractInvoice.getInvoiceStatusId().getId()
						== ItemConstants.ITEM_INVOICE_CANCEL) {
					continue;
				} else {
					invoiceMsg = "Some of invoices related to the Contract have not been canceled or have not been completed and can not be canceled.";
					break;
				}
			}
		}

		List<ContractPayment> paymentList = contractPaymentService.findByContract(contract);
		if (!ObjectUtils.isEmpty(paymentList)) {
			for (ContractPayment contractPayment : paymentList) {

				if (contractPayment.getPaymentStatus() != null && contractPayment.getPaymentStatus().getId()
						== ItemConstants.ITEM_PAYMENT_CANCEL) {
					continue;
				} else {
					paymentMsg = "Some of payments related to the Contract have not been canceled or have not been completed and can not be canceled.";

					break;
				}
			}
		}

		if (!invoiceMsg.equals("") || !paymentMsg.equals("")) {
			if (!invoiceMsg.equals("") && !paymentMsg.equals("")) {
				NotificationUtil.error(
						"Some of payments and invoices related to the Contract have not been canceled or have not been completed and can not be canceled.");
			} else {
				if (!invoiceMsg.equals("")) {
					NotificationUtil.error(invoiceMsg);
				}

				if (!paymentMsg.equals("")) {
					NotificationUtil.error(paymentMsg);
				}
			}

			return;
		}

		ProcessDefinition processDefintition;

		String ContractConfirm = acService.findByTeamIdAndProcessName(contract.getProfitCenter(), "ContractConfirm");
		String RGLContractConfirm = acService.findByTeamIdAndProcessName(contract.getProfitCenter(),
				"RGLContractConfirm");

		List<Company> companyList = new ArrayList<>();
		for (String c : applicationConfiguration.getEquivalentIntLe()) {
			companyList.add(companyService.findByCodeAndCompanyType(c,ItemEnum.getInstance().COMPANY_TYPE_COMMERCIAL_TRADER.getItem()));
		}

		if (companyList.contains(contract.getCounterpartyId())) {
			processDefintition = repositoryService.createProcessDefinitionQuery()
					.processDefinitionKey(RGLContractConfirm).latestVersion().singleResult();
		} else {
			processDefintition = repositoryService.createProcessDefinitionQuery().processDefinitionKey(ContractConfirm)
					.latestVersion().singleResult();
		}

		List<Task> taskList;
		if (companyList.contains(contract.getCounterpartyId())) {
			taskList = taskService.createTaskQuery().processVariableValueEquals("eventType", "Contract")
					.processDefinitionKey(RGLContractConfirm)
					.processVariableValueEquals("eventId", new Integer(contract.getId()).toString()).list();
		} else {
			taskList = taskService.createTaskQuery().processVariableValueEquals("eventType", "Contract")
					.processDefinitionKey(ContractConfirm)
					.processVariableValueEquals("eventId", new Integer(contract.getId()).toString()).list();
		}

		if(!ObjectUtils.isEmpty(taskList)) {
			//对于被拒绝状态的合同，存在审批流，根据流程图可知，此时只有一个任务，完成这个任务，流程就结束了
			for (Task task : taskList) {
				Map<String, String> processInsteanceVariables = new HashMap<>();
				processInsteanceVariables.put("RejectedAction", "Delete");
				taskService.setVariables(task.getId(), processInsteanceVariables);
				taskService.setAssignee(task.getId(), getCurrentUser().getUserid());
				taskService.complete(task.getId());
			}
		}else {
			//对于草稿状态无法通过流程修改状态只能手动处理一下了。			
			contract.setStatusId(ContractStatusEnum.getInstance().Contract_Cancel.getStatus());
			contractService.save(contract);
		}
		
		List<Contractresource> resourceList = contractresourceService.findByContract(contract);
		for (Contractresource resource : resourceList) {
			blResourceMappingService.cancelResource(resource);
		}

		UI.getCurrent().getNavigator().navigateTo(ContractView.CONTRACT_VIEW);
		ContractView view = (ContractView) UI.getCurrent().getNavigator().getCurrentView();
		ContractStatus cs = new ContractStatus();
		cs.setId(8);
		cs.setStatusName("Contract Cancel");
		view.updateData(cs);

	}

	public void contactPostCancel() {

		List<Task> taskList = taskService.createTaskQuery().processVariableValueEquals("eventType", "Contract")
				.processVariableValueEquals("eventId", new Integer(contract.getId()).toString()).list();
		boolean cancelPostFlag = true;
		for (Task task : taskList) {
			if (task.getName().equalsIgnoreCase("Team Leader Approve")) {
				runtimeService.messageEventReceived("cancelMessage", task.getExecutionId());
			} else {

				cancelPostFlag = false;
			}

		}
		if (cancelPostFlag) {
			ContractStatus cs = new ContractStatus();

			cs.setId(ItemConstants.CONTRACT_STATUS_ContractDraft);
			contract.setStatusId(cs);
			contractService.save(contract);

			UI.getCurrent().getNavigator().navigateTo(ContractView.CONTRACT_VIEW);
			ContractView view = (ContractView) UI.getCurrent().getNavigator().getCurrentView();
			cs.setStatusName("Contract Draft");
			view.updateData(cs);
		} else {
			NotificationUtil.error("Team Leader has approval this contract. Can't cancel the approval loop.");
		}

	}

	private void contactAmendCancel() {

		List<Task> taskList = taskService.createTaskQuery().processVariableValueEquals("eventType", "Contract")
				.processVariableValueEquals("eventId", new Integer(contract.getId()).toString()).list();
		for (Task task : taskList) {
			Map<String, String> processInsteanceVariables = new HashMap<>();
			processInsteanceVariables.put("RejectedAction", "Delete");
			taskService.setVariables(task.getId(), processInsteanceVariables);
			taskService.setAssignee(task.getId(), getCurrentUser().getUserid());
			taskService.complete(task.getId());
		}

		String ContractAmend = acService.findByTeamIdAndProcessName(contract.getProfitCenter(), "ContractAmend");

		ProcessDefinition processDefintition = repositoryService.createProcessDefinitionQuery()
				.processDefinitionKey(ContractAmend).latestVersion().singleResult();
		if (taskList.size() == 0) {
			Map<String, String> variables = new HashMap<String, String>();
			variables.put("costCenter", contract.getCostCenter().getCostCenterCode());
			variables.put("eventType", "Contract");
			variables.put("eventAction", "Delete");
			variables.put("eventUser", getCurrentUser().getUserid());
			variables.put("eventId", new Integer(contract.getId()).toString());

			formService.submitStartFormData(processDefintition.getId(), variables);
		}

		UI.getCurrent().getNavigator().navigateTo(ContractView.CONTRACT_VIEW);
		ContractView view = (ContractView) UI.getCurrent().getNavigator().getCurrentView();
		view.updateData(null);

	}

	public void ContactTerminateMessagBox() {
		String invoiceMsg = "";
		String paymentMsg = "";

		List<ContractInvoice> invoiceList = contractInvoiceService.findByContract(contract);
		if (!ObjectUtils.isEmpty(invoiceList)) {

			for (ContractInvoice contractInvoice : invoiceList) {

				if (contractInvoice.getInvoiceStatusId() != null && (contractInvoice.getInvoiceStatusId()
						.getId() == ItemConstants.ITEM_INVOICE_CANCEL
						|| contractInvoice.getInvoiceStatusId().getId() == ItemConstants.ITEM_INVOICE_COMPLETED)) {
					continue;
				} else {
					invoiceMsg = "Some of invoices related to the Contract have not been canceled or have not been completed and can not be terminated.";
					break;
				}
			}
		}

		List<ContractPayment> paymentList = contractPaymentService.findByContract(contract);
		if (!ObjectUtils.isEmpty(paymentList)) {
			for (ContractPayment contractPayment : paymentList) {

				if (contractPayment.getPaymentStatus() != null && (contractPayment.getPaymentStatus()
						.getId() == ItemConstants.ITEM_PAYMENT_CANCEL
						|| contractPayment.getPaymentStatus().getId() == ItemConstants.ITEM_PAYMENT_COMPLETED)) {
					continue;
				} else {
					paymentMsg = "Some of payments related to the Contract have not been canceled or have not been completed and can not be terminated.";

					break;
				}
			}
		}

		if (!invoiceMsg.equals("") || !paymentMsg.equals("")) {
			if (!invoiceMsg.equals("") && !paymentMsg.equals("")) {
				NotificationUtil.error(
						"Some of payments and invoices related to the Contract have not been canceled or have not been completed and can not be terminated.");
			} else {
				if (!invoiceMsg.equals("")) {
					NotificationUtil.error(invoiceMsg);
				}

				if (!paymentMsg.equals("")) {
					NotificationUtil.error(paymentMsg);
				}
			}

			return;
		}

		terminateOrHedgeContract(ContractStatusEnum.getInstance().Contract_Terminated.getStatus());
	}

	public void ContactHedgeMessagBox() {
		terminateOrHedgeContract(ContractStatusEnum.getInstance().Contract_Hedged.getStatus());
	}

	private void terminateOrHedgeContract(ContractStatus contractStatus) {
		contract.setStatusId(contractStatus);
		contract.setUpdateBy(getCurrentUser());
		contract.setUpdateTime(new Date());
		contractService.save(contract);

		// 出口合同Termiate和Hedged的时候需要检查该合同资源有没有匹配对应的进口提单，如果有的话需要删掉提单匹配。
		if (contract.getRoleId().equals(ItemEnum.getInstance().CONTRACT_ROLE_SELLER.getItem())) {
			List<Contractresource> resourceList = contractresourceService.findByContract(contract);
			for (Contractresource resource : resourceList) {
				blResourceMappingService.cancelResource(resource);
			}
		}

		UI.getCurrent().getNavigator().navigateTo(ContractView.CONTRACT_VIEW);
		ContractView view = (ContractView) UI.getCurrent().getNavigator().getCurrentView();
		view.updateData(contractStatus);
	}

	// 编辑合同主信息
	private void buildEditMainInfo() {

		if (this.contract.getStatusId().getId() == ItemConstants.CONTRACT_STATUS_ContractAmend
				|| contract.getStatusId().getId() == ItemConstants.CONTRACT_STATUS_ContractAmendPost
				|| this.contract.getStatusId().getId() == ItemConstants.CONTRACT_STATUS_ContractAmendReject) {
			amendContract = contractAmendService.findLatestAmend(contract.getId());
		}

		mainInfoLayout.removeAllComponents();

		// 自定义容器
		mainInfoPanel = new ERPPanel();
		mainInfoPanel.setHeader(StringConstants.Main_Detail);
		mainInfoLayout.addComponent(mainInfoPanel);

		// gridview
		GridLayout mainInfo = new GridLayout(6, 12);
		mainInfo.addStyleName("erp-form");
		mainInfo.setWidth("100%");
		mainInfo.setSpacing(true);
		mainInfoPanel.addBodyContent(mainInfo);
		// mainInfo.setCaption("Main Detail");

		// ****************************** Line 1 *****************************
		// Contract Reference
		Label ContractReference = new Label(StringConstants.CONTRACT_REFERENCEE + ":");
		ContractReference.addStyleName("erp-form-label");
		refName = new Label(contract.getContractId());
		refName.addStyleName("erp-form-label");

		// Role
		Label Role = new Label(StringConstants.CONTRACT_BUY_SELL + ":");
		Role.addStyleName("erp-form-label");

		roleValue = new OptionGroup();
		roleValue.addStyleName("erp-radio");
		roleValue.setRequired(true);
		roleValue.setRequiredError("Buy/Sell can not be null.");
		ItemGroup roleValueGroup = new ItemGroup();
		roleValueGroup.setId(ItemConstants.GROUP_CONTRACT_ROLE);
		List<Item> roleValueList = itemService.findByItemGroup(roleValueGroup);
		BeanItemContainer<Item> roleValueContainer = new BeanItemContainer<Item>(Item.class);
		roleValueContainer.addAll(roleValueList);
		roleValue.setContainerDataSource(roleValueContainer);
		roleValue.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		roleValue.setItemCaptionPropertyId("name");
		roleValue.setValue(contract.getRoleId());
		roleValue.setEnabled(false);
		roleValue.addStyleName("horizontal");

		// Status
		Label statusLabel = new Label(StringConstants.CONTRACT_STATUS + ":");
		statusLabel.addStyleName("erp-form-label");

		statusValue = new Label();
		statusValue.setEnabled(false);
		statusValue.addStyleName("erp-form-label");

		// ****************************** Line 2 *****************************
		// Offer Counterparty
		Label offerCounterparty = new Label(StringConstants.CONTRACT_OFFER_COUNTERPARTY + ":");
		offerCounterparty.addStyleName("erp-form-label");

		offerCounterpartyValue = new ErpComboBox();
		offerCounterpartyValue.addStyleName("erp-form-control");
		List<Company> offerCounterpartyValueList = companyService
				.findActiveByCompanyTypeId(ItemEnum.getInstance().COMPANY_TYPE_COMMERCIAL_TRADER.getId());
		BeanItemContainer<Company> offerCounterpartyValueContainer = new BeanItemContainer<Company>(Company.class);
		offerCounterpartyValueContainer.addAll(offerCounterpartyValueList);
		offerCounterpartyValue.setContainerDataSource(offerCounterpartyValueContainer);
		offerCounterpartyValue.setValue(contract.getOfferCounterparty());

		// Contract Counterparty:
		Label Counterparty = new Label(StringConstants.CONTRACT_COUNTERPARTY + ":");
		Counterparty.addStyleName("erp-form-label");
		CounterpartyValue = new ErpComboBox();
		CounterpartyValue.addStyleName("erp-form-control");
		CounterpartyValue.setRequired(true);
		CounterpartyValue.setRequiredError("Contract Counterparty can not be null.");
		List<Company> CounterpartyValueList = companyService
				.findActiveByCompanyTypeId(ItemEnum.getInstance().COMPANY_TYPE_COMMERCIAL_TRADER.getId());
		BeanItemContainer<Company> CounterpartyValueContainer = new BeanItemContainer<Company>(Company.class);
		CounterpartyValueContainer.addAll(CounterpartyValueList);
		CounterpartyValue.setContainerDataSource(CounterpartyValueContainer);
		if (contract.getCounterpartyId() != null)
			CounterpartyValue.setValue(contract.getCounterpartyId());
		else
			CounterpartyValue.setValue(contract.getOfferCounterparty());

		CounterpartyValue.addValueChangeListener(e -> {
			Contract tmp = new Contract();

			if (CounterpartyValue.getValue() != null)
				tmp.setCounterpartyId((Company) CounterpartyValue.getValue());

			if (ICounterpartyValue.getValue() != null)
				tmp.setInvoiceCounterpartyId((Company) ICounterpartyValue.getValue());

			List<LongTermContract> longTermContractList = longTermContractService.findByContractAndConfirmStatus(tmp);
			longTermContractContainer.removeAllItems();
			longTermContractContainer.addAll(longTermContractList);
		});

		// LC issuer
		Label Scounterparty;
		if (contract.getRoleId().getId() == ItemConstants.ITEM_ROLE_SELLER) {
			Scounterparty = new Label(StringConstants.LC_ISSUER + ":");
		} else {
			Scounterparty = new Label(StringConstants.LC_BENEFICIARY + ":");
		}

		Scounterparty.addStyleName("erp-form-label");
		SCounterpartyValue = new ErpComboBox();
		SCounterpartyValue.addStyleName("erp-form-control");
		List<Company> SCounterpartyValueList = companyService
				.findActiveByCompanyTypeId(ItemEnum.getInstance().COMPANY_TYPE_COMMERCIAL_TRADER.getId());
		BeanItemContainer<Company> SCounterpartyValueContainer = new BeanItemContainer<Company>(Company.class);
		SCounterpartyValueContainer.addAll(SCounterpartyValueList);
		SCounterpartyValue.setContainerDataSource(SCounterpartyValueContainer);
		SCounterpartyValue.setValue(contract.getShipCounterpartyId());

		// ****************************** Line 3 *****************************
		// Settlement Counterparty
		Label Icounterparty = new Label(StringConstants.SETTLEMENT_COUNTERPARTY + ":");
		Icounterparty.addStyleName("erp-form-label");
		ICounterpartyValue = new ErpComboBox();
		ICounterpartyValue.addStyleName("erp-form-control");
		List<Company> ICounterpartyValueList = companyService
				.findActiveByCompanyTypeId(ItemEnum.getInstance().COMPANY_TYPE_COMMERCIAL_TRADER.getId());
		BeanItemContainer<Company> ICounterpartyValueContainer = new BeanItemContainer<Company>(Company.class);
		ICounterpartyValueContainer.addAll(ICounterpartyValueList);
		ICounterpartyValue.setContainerDataSource(ICounterpartyValueContainer);
		ICounterpartyValue.setValue(contract.getInvoiceCounterpartyId());

		ICounterpartyValue.addValueChangeListener(e -> {
			Contract tmp = new Contract();

			if (CounterpartyValue.getValue() != null)
				tmp.setCounterpartyId((Company) CounterpartyValue.getValue());

			if (ICounterpartyValue.getValue() != null)
				tmp.setInvoiceCounterpartyId((Company) ICounterpartyValue.getValue());

			List<LongTermContract> longTermContractList = longTermContractService.findByContractAndConfirmStatus(tmp);
			longTermContractContainer.removeAllItems();
			longTermContractContainer.addAll(longTermContractList);
		});

		// Regard as Counterparty
		Label regardCounterparty = new Label(StringConstants.REGARD_AS_COUNTERPARY + ":");
		regardCounterparty.addStyleName("erp-form-label");
		regardCounterpartyValue = new ComboBox();
		regardCounterpartyValue.addStyleName("erp-form-control");
		regardCounterpartyValue.setRequired(true);
		regardCounterpartyValue.setRequiredError("Regard Counterparty can not be null.");
		List<Company> regardCounterpartyValueList = companyService
				.findActiveByCompanyTypeId(ItemEnum.getInstance().COMPANY_TYPE_CHINESE.getId());
		BeanItemContainer<Company> regardCounterpartyValueContainer = new BeanItemContainer<Company>(Company.class);
		regardCounterpartyValueContainer.addAll(regardCounterpartyValueList);
		regardCounterpartyValue.setContainerDataSource(regardCounterpartyValueContainer);
		// 设置模式
		regardCounterpartyValue.setItemCaptionMode(ItemCaptionMode.EXPLICIT);
		// 设置标题
		List<Company> companys = regardCounterpartyValueContainer.getItemIds();
		for (Company company : companys) {
			String caption = StringUtils.isTrimEmpty(company.getCompanyNameCn()) ? company.getCompanyName()
					: company.getCompanyNameCn();
			regardCounterpartyValue.setItemCaption(company, caption);
		}

		regardCounterpartyValue.setValue(contract.getRegardCounterpartyId());

		// Broker
		Label Broker = new Label(StringConstants.BROKER + ":");
		Broker.addStyleName("erp-form-label");
		BrokerValue = new ErpComboBox();
		BrokerValue.addStyleName("erp-form-control");
		List<Company> BrokerValueList = companyService
				.findActiveByCompanyTypeId(ItemEnum.getInstance().COMPANY_TYPE_TRADE_BROKER.getId());
		BeanItemContainer<Company> BrokerValueContainer = new BeanItemContainer<Company>(Company.class);
		BrokerValueContainer.addAll(BrokerValueList);
		BrokerValue.setContainerDataSource(BrokerValueContainer);
		BrokerValue.setValue(contract.getBroker());

		// ****************************** Line 4 *****************************
		// Contract Date
		Label ContractDate = new Label(StringConstants.CONTRACT_DATE + ":");
		ContractDate.addStyleName("erp-form-label");
		contractDateValue = new DateField();
		contractDateValue.addStyleName("erp-form-control");
		contractDateValue.setDateFormat("yyyy-MM-dd");
		if (contract.getContractDate() == null) {
			contractDateValue.setValue(new Date());
		} else {
			contractDateValue.setValue(contract.getContractDate());
		}

		Label offerConfirmationDate = new Label(StringConstants.OFFER_CONFIRMATION_DATE + ":");
		offerConfirmationDate.addStyleName("erp-form-label");
		offerConfirmationDateValue = new DateField();
		offerConfirmationDateValue.addStyleName("erp-form-control");
		offerConfirmationDateValue.setDateFormat("yyyy-MM-dd");
		offerConfirmationDateValue.setValue(contract.getOfferConfirmationDate());

		// 录入日期，BE-482
		Label createDateLabel = new Label(StringConstants.CREATE_DATE + ":");
		createDateLabel.addStyleName("erp-form-label");
		createDateValue = new DateField();
		createDateValue.addStyleName("erp-form-control");
		createDateValue.setDateFormat("yyyy-MM-dd");
		createDateValue.setValue(contract.getCreateTime());
		
		Label contractSignDueDateLabel = new Label(StringConstants.CONTRACT_DEADLINE + ":");
		contractSignDueDateLabel.addStyleName("erp-form-label");
		contractSignDueDateValue = new DateField();
		contractSignDueDateValue.setStyleName("erp-form-control");
		contractSignDueDateValue.setDateFormat("yyyy-MM-dd");
		contractSignDueDateValue.setValue(contract.getContractSignDeadline());

		// ****************************** Line 5 *****************************
		// Contract Type
		Label ContractType = new Label(StringConstants.CONTRACT_TYPE);
		ContractType.addStyleName("erp-form-label");
		contractTypeValue = new ComboBox();
		contractTypeValue.addStyleName("erp-form-control");
		contractTypeValue.setRequired(true);
		contractTypeValue.setRequiredError("Contract Type can not be null.");
		ItemGroup contractTypeGroup = new ItemGroup();
		contractTypeGroup.setId(ItemConstants.GROUP_CONTRACT_TYPE);
		List<Item> contractTypeList = itemService.findByItemGroup(contractTypeGroup);
		BeanItemContainer<Item> contractTypeValueContainer = new BeanItemContainer<Item>(Item.class);
		contractTypeValueContainer.addAll(contractTypeList);
		contractTypeValue.setContainerDataSource(contractTypeValueContainer);
		contractTypeValue.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		contractTypeValue.setItemCaptionPropertyId("name");
		contractTypeValue.setValue(contract.getContractTypeId());

		contractTypeValue.addValueChangeListener(e -> {
			boolean visible = false;
			if (contractTypeValue.getValue() != null) {
				Item type = (Item) contractTypeValue.getValue();

				if (type.getName().startsWith("LTC")) {
					visible = true;
					LongTermContract.setVisible(visible);
					longTermContractValue.setVisible(visible);
					longTermContractValue.setRequired(visible);
					mainInfo.removeComponent(2, 4);
					mainInfo.removeComponent(3, 4);
					mainInfo.addComponent(LongTermContract, 2, 4);
					mainInfo.addComponent(longTermContractValue, 3, 4);
				}else if(type.getName().startsWith("LC Agency")) {
					mainInfo.removeComponent(2, 4);
					mainInfo.removeComponent(3, 4);
					mainInfo.addComponent(lcAgentLabel, 2, 4);
					mainInfo.addComponent(lcAgentValue, 3, 4);
				}else {
					mainInfo.removeComponent(2, 4);
					mainInfo.removeComponent(3, 4);
				}
			}

			Contract tmp = new Contract();

			if (CounterpartyValue.getValue() != null)
				tmp.setCounterpartyId((Company) CounterpartyValue.getValue());

			if (ICounterpartyValue.getValue() != null)
				tmp.setInvoiceCounterpartyId((Company) ICounterpartyValue.getValue());

			List<LongTermContract> longTermContractList = longTermContractService.findByContractAndConfirmStatus(tmp);
			longTermContractContainer.removeAllItems();
			longTermContractContainer.addAll(longTermContractList);
		});

		String typeValue = contract.getContractTypeId() == null ? "" : contract.getContractTypeId().getName();

		// Contract Type
		lcAgentLabel = new Label("LC Agent:");
		lcAgentLabel.addStyleName("erp-form-label");
		lcAgentValue = new ErpComboBox();
		lcAgentValue.addStyleName("erp-form-control");
		List<Company> lcAgentValueList = companyService
				.findActiveByCompanyTypeId(ItemEnum.getInstance().COMPANY_TYPE_COMMERCIAL_TRADER.getId());
		BeanItemContainer<Company> lcAgentValueContainer = new BeanItemContainer<Company>(Company.class);
		lcAgentValueContainer.addAll(lcAgentValueList);
		lcAgentValue.setContainerDataSource(lcAgentValueContainer);
		
		lcAgentValue.setValue(contract.getLcAgent());

		LongTermContract = new Label("Long Term Contract:");
		LongTermContract.addStyleName("erp-form-label");
		LongTermContract.setVisible(typeValue.startsWith("LTC"));
		longTermContractValue = new ComboBox();
		longTermContractValue.addStyleName("erp-form-control");
		longTermContractValue.setVisible(typeValue.startsWith("LTC"));
		longTermContractValue.setRequired(typeValue.startsWith("LTC"));
		longTermContractValue.setRequiredError("Long Term Contract can not be null.");

		longTermContractContainer = new BeanItemContainer<LongTermContract>(LongTermContract.class);
		longTermContractValue.setContainerDataSource(longTermContractContainer);
		longTermContractValue.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		longTermContractValue.setItemCaptionPropertyId("counterpartyRef");
		longTermContractValue.setNullSelectionAllowed(false);

		if (contract.getContractTypeId() != null) {
			if (contract.getContractTypeId().getName().startsWith("LTC")) {
				List<LongTermContract> longTermContractList = longTermContractService.findByConfirmStatus();
				longTermContractContainer.removeAllItems();
				longTermContractContainer.addAll(longTermContractList);
			}
		}

		longTermContractValue.setValue(contract.getLongTermContract());

		longTermContractValue.addValueChangeListener(e -> {
			try {
				longTermContractValue.validate();
			} catch (InvalidValueException invalidValueException) {
				NotificationUtil.show(invalidValueException.getMessage());
				longTermContractValue.setValidationVisible(true);
			}
		});

		// Counterparty Ref
		Label CounterpartyRef = new Label(StringConstants.COUNTERPARY_REF + ":");
		CounterpartyRef.addStyleName("erp-form-label");
		CounterpartyRefValue = new TextField();
		CounterpartyRefValue.addStyleName("erp-form-control");
		if (contract.getCounterpartyRef() != null && !contract.getCounterpartyRef().equals(""))
			CounterpartyRefValue.setValue(contract.getCounterpartyRef());
		CounterpartyRefValue
				.addValidator(new StringLengthValidator("The Counterparty Ref must be 0-50 characters.", 0, 50, true));

		// CIQ Due Date
		Label ciqDueDateLabel = new Label(StringConstants.CIQ_DUE_DATE_AFTER_NOR + ":");
		ciqDueDateLabel.addStyleName("erp-form-label");

		HorizontalLayout ciqLayout = new HorizontalLayout();
		ciqDueDateValue = new TextField();
		if (contract.getCiqDueDate() != null && !contract.getCiqDueDate().equals(""))
			ciqDueDateValue.setValue(contract.getCiqDueDate().toString());
		ciqDueDateValue.addStyleName("erp-form-control");
		ciqDueDateValue.setRequired(true);
		Label daysLabel = new Label("days");
		daysLabel.addStyleName("erp-form-label");
		ciqLayout.addComponents(ciqDueDateValue, daysLabel);

		// ****************************** Line 6 *****************************
		// Trader
		Label Trader = new Label(StringConstants.TRADER + ":");
		Trader.addStyleName("erp-form-label");
		TraderValue = new ComboBox();
		TraderValue.addStyleName("erp-form-control");
		TraderValue.setRequired(true);
		TraderValue.setRequiredError("Trader can not be null.");
		List<User> TraderValueList = userService.findTrader();
		BeanItemContainer<User> TraderValueContainer = new BeanItemContainer<User>(User.class);
		TraderValueContainer.addAll(TraderValueList);
		TraderValue.setContainerDataSource(TraderValueContainer);
		TraderValue.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		TraderValue.setItemCaptionPropertyId("userid");
		TraderValue.setValue(contract.getTraderId());

		// Operation User
		Label OperationUser = new Label(StringConstants.OPERATION_USERR + ":");
		OperationUser.addStyleName("erp-form-label");
		OperationUserValue = new ComboBox();
		OperationUserValue.setEnabled(false);
		OperationUserValue.addStyleName("erp-form-control");
		OperationUserValue.setRequired(true);
		OperationUserValue.setRequiredError("Operation User can not be null.");
		List<User> OperationUserValueList = userService.findAll();
		BeanItemContainer<User> OperationUserValueContainer = new BeanItemContainer<User>(User.class);
		OperationUserValueContainer.addAll(OperationUserValueList);
		OperationUserValue.setContainerDataSource(OperationUserValueContainer);
		OperationUserValue.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		OperationUserValue.setItemCaptionPropertyId("userid");
		OperationUserValue.setValue(contract.getOperationUserId());

		// ****************************** Line 7 *****************************
		// Payment Terms
		Label PaymentTerms = new Label(StringConstants.PAYMENT_TERMS + ":");
		PaymentTerms.addStyleName("erp-form-label");
		PaymentTermsValue = new ComboBox();
		PaymentTermsValue.setRequired(true);
		PaymentTermsValue.setRequiredError("Payment Terms can not be null.");
		PaymentTermsValue.addStyleName("erp-form-control");
		ItemGroup PaymentTermsValueGroup = new ItemGroup();
		PaymentTermsValueGroup.setId(ItemConstants.GROUP_PAYMENT_TERM);
		List<Item> PaymentTermsValueList = itemService.findByItemGroup(PaymentTermsValueGroup);
		BeanItemContainer<Item> PaymentTermsValueContainer = new BeanItemContainer<Item>(Item.class);
		PaymentTermsValueContainer.addAll(PaymentTermsValueList);
		PaymentTermsValue.setContainerDataSource(PaymentTermsValueContainer);
		PaymentTermsValue.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		PaymentTermsValue.setItemCaptionPropertyId("name");
		PaymentTermsValue.setValue(contract.getPaymentTermId());

		Label paymentDueDate = new Label();

		// zcx最后付款日期

		paymentDueDate.addStyleName("erp-form-label");

		HorizontalLayout paymentDueDateLayout = new HorizontalLayout();
		paymentDueDateLayout.setWidth("250px");
		paymentDueDatePre = new ComboBox();
		paymentDueDatePre.addStyleName("erp-form-control");
		paymentDueDatePre.setNullSelectionItemId("");
		paymentDueDatePre.setWidth("80px");
		// 设置模式
		paymentDueDatePre.setItemCaptionMode(ItemCaptionMode.EXPLICIT);
		// 设置标题
		paymentDueDatePre.addItem("DC");
		paymentDueDatePre.setItemCaption("DC", "after Custom Declaration");
		paymentDueDatePre.addItem("SD");
		paymentDueDatePre.setItemCaption("SD", "after Vessel Pass SG");
		paymentDueDatePre.addItem("LD");
		paymentDueDatePre.setItemCaption("LD", "after B/L Issue");
		paymentDueDatePre.addItem("CD");
		paymentDueDatePre.setItemCaption("CD", "after Contract");
		paymentDueDatePre.addItem("CS");
		paymentDueDatePre.setItemCaption("CS", "after Contract Sign Date");
		paymentDueDatePre.addItem("LA");
		paymentDueDatePre.setItemCaption("LA", "after receiving written notice about actual laycan");
		paymentDueDatePre.addItem("LP");
		paymentDueDatePre.setItemCaption("LP", "after load port documents");
		paymentDueDatePre.addItem("VN");
		paymentDueDatePre.setItemCaption("LP", "after Vessel Nomination");
		paymentDueDatePre.addItem("DD");
		paymentDueDatePre.setItemCaption("DD", "Determine the date");
//		paymentDueDatePre.select("DD");
		// payment terms的值为lc时，不添加'Before Laycan Start' BE-691
		Item its = (Item) PaymentTermsValue.getValue();
		if (its != null) {
			if (its.getName().contains("L/C")) {
				paymentDueDate.setValue(StringConstants.LATEST_LC_ISSUE_DATE + ":");
			} else {
				paymentDueDate.setValue(StringConstants.LATEST_PAYMENT_DUE_DATE + ":");
				paymentDueDatePre.addItem("BD");
				paymentDueDatePre.setItemCaption("BD", "Before Laycan Start");
			}
		} else {
			paymentDueDate.setValue(StringConstants.LATEST_LC_ISSUE_DATE + ":");
		}

		PaymentTermsValue.addValueChangeListener(e -> {
			Item it = (Item) PaymentTermsValue.getValue();
			if (it != null) {
				if (it.getName().equals("L/C")) {
					paymentDueDate.setValue(StringConstants.LATEST_LC_ISSUE_DATE + ":");
					if (!paymentDueDatePre.getItemCaption("BD").equals("")) {
						paymentDueDatePre.removeItem("BD");
					}
				} else {
					paymentDueDate.setValue(StringConstants.LATEST_PAYMENT_DUE_DATE + ":");
					paymentDueDatePre.addItem("BD");
					paymentDueDatePre.setItemCaption("BD", "Before Laycan Start");
				}
			} else {
				paymentDueDate.setValue(StringConstants.LATEST_LC_ISSUE_DATE + ":");
				if (!paymentDueDatePre.getItemCaption("BD").equals("")) {
					paymentDueDatePre.removeItem("BD");
				}
			}
		});

		String name = contract.getPaymentDueDate();
		String lastName = "";
		if (name != null) {
			String preName = name.substring(0, 2);
			if (preName.equals("LD")) {
				paymentDueDatePre.select("LD");
			} else if (preName.equals("CD")) {
				paymentDueDatePre.select("CD");
			} else if (preName.equals("DD")) {
				paymentDueDatePre.select("DD");
			} else if (preName.equals("BD")) {
				paymentDueDatePre.select("BD");
			} else if (preName.equals("SD")) {
				paymentDueDatePre.select("SD");
			} else if (preName.equals("LA")) {
				paymentDueDatePre.select("LA");
			}else if (preName.equals("LP")) {
				paymentDueDatePre.select("LP");
			}else if (preName.equals("CS")) {
				paymentDueDatePre.select("CS");
			}else if (preName.equals("VN")) {
				paymentDueDatePre.select("VN");
			}
			
			
			lastName = name.substring(2, name.length());
		}
		VerticalLayout varyLayout = new VerticalLayout();
		Label dayLabel = new Label("days");

		if (paymentDueDatePre.getValue()==null||paymentDueDatePre.getValue().equals("DD")) {
			dayLabel.setVisible(false);
		}
		
		paymentDueDateLayout.addComponents(paymentDueDatePre, varyLayout, dayLabel);

		paymentDueDateTxt = new TextField();
		paymentDueDateTxt.setVisible(false);
		paymentDueDateTxt.setWidth("80px");
		paymentDueDateTxt.setValue(lastName);
		paymentDueDateTxt.setRequired(true);
		paymentDueDateTxt.addValidator(new RegexpValidator("^\\d{1,10}$", "The Days is a positive Integer."));

		varyLayout.addComponent(paymentDueDateTxt);
		varyLayout.setComponentAlignment(paymentDueDateTxt, Alignment.MIDDLE_LEFT);

		// mainInfo.addComponent(dayLabel, 2 , 6);

		varyLayout.addComponent(paymentDueDateTxt);
		varyLayout.setComponentAlignment(paymentDueDateTxt, Alignment.MIDDLE_LEFT);

		paymentDueDateDte = new DateField();
		varyLayout.addComponent(paymentDueDateDte);
		varyLayout.setComponentAlignment(paymentDueDateDte, Alignment.MIDDLE_LEFT);
		paymentDueDateDte.setVisible(true);
		paymentDueDateDte.setRequired(true);
		paymentDueDateDte.setWidth("120px");
		paymentDueDateDte.setDateFormat("yyyy-MM-dd");
		paymentDueDateDte.setRequiredError("Date can not be null.");

		if (contract.getPaymentDueDate() != null) {
			String paymentDueDatevalue = contract.getPaymentDueDate();
			if (!StringUtils.isTrimEmpty(paymentDueDatevalue)) {
				if (paymentDueDatevalue.startsWith("DD")) {
					paymentDueDatePre.select("DD");

					String str = paymentDueDatevalue.substring(2, paymentDueDatevalue.length());
					Date date = null;
					DateFormat df = new SimpleDateFormat("yyyy-MM-dd");
					try {
						if (!StringUtils.isTrimEmpty(str))
							date = df.parse(str);
					} catch (java.text.ParseException e1) {
						e1.printStackTrace();
					}
					dayLabel.setVisible(false);
					paymentDueDateDte.setValue(date);
					paymentDueDateDte.setVisible(true);
					paymentDueDateDte.setRequired(true);

					paymentDueDateTxt.setVisible(false);
					paymentDueDateTxt.setRequired(false);

				} else {
					if (paymentDueDatevalue.startsWith("LD")) {
						paymentDueDatePre.select("LD");
					} else if (paymentDueDatevalue.startsWith("CD")) {
						paymentDueDatePre.select("CD");
					} else if (paymentDueDatevalue.startsWith("BD")) {
						paymentDueDatePre.select("BD");
					} else if (paymentDueDatevalue.startsWith("SD")) {
						paymentDueDatePre.select("SD");
					} else if (paymentDueDatevalue.startsWith("LA")) {
						paymentDueDatePre.select("LA");
					}else if (paymentDueDatevalue.startsWith("DC")) {
						paymentDueDatePre.select("DC");
					}else if (paymentDueDatevalue.startsWith("LP")) {
						paymentDueDatePre.select("LP");
					}else if (paymentDueDatevalue.startsWith("CS")) {
						paymentDueDatePre.select("CS");
					}else if (paymentDueDatevalue.startsWith("VN")) {
						paymentDueDatePre.select("VN");
					}

					
					paymentDueDateDte.setVisible(false);
					paymentDueDateDte.setRequired(false);
					dayLabel.setVisible(true);
					paymentDueDateTxt.setValue(paymentDueDatevalue.substring(2, paymentDueDatevalue.length()));
					paymentDueDateTxt.setVisible(true);
					paymentDueDateTxt.setRequired(true);
				}
			}
		}

		varyLayout.addComponents(paymentDueDateTxt, paymentDueDateDte);

		paymentDueDatePre.addValueChangeListener(e -> {
			if (paymentDueDatePre.getValue() != null) {
				if (paymentDueDatePre.getValue().equals("DD")) {
					paymentDueDateDte.setVisible(true);
					paymentDueDateDte.setRequired(true);

					dayLabel.setVisible(false);
					paymentDueDateTxt.setVisible(false);
					paymentDueDateTxt.setRequired(false);
				} else if (paymentDueDatePre.getValue().equals("LD") || paymentDueDatePre.getValue().equals("CD")
						|| paymentDueDatePre.getValue().equals("BD") || paymentDueDatePre.getValue().equals("SD")
						|| paymentDueDatePre.getValue().equals("DC")|| paymentDueDatePre.getValue().equals("LA")
						|| paymentDueDatePre.getValue().equals("LP")|| paymentDueDatePre.getValue().equals("CS")|| paymentDueDatePre.getValue().equals("VN")) {
					paymentDueDateDte.setVisible(false);
					paymentDueDateDte.setRequired(false);

					paymentDueDateTxt.setValue("");
					dayLabel.setVisible(true);
					paymentDueDateTxt.setVisible(true);
					paymentDueDateTxt.setRequired(true);
				}
			}

		});

		mainInfo.addComponent(ContractReference, 0, 0);
		mainInfo.addComponent(refName, 1, 0);
		mainInfo.addComponent(Role, 2, 0);
		mainInfo.addComponent(roleValue, 3, 0);
		mainInfo.addComponent(statusLabel, 4, 0);
		mainInfo.addComponent(statusValue, 5, 0);
		mainInfo.addComponent(offerCounterparty, 0, 1);
		mainInfo.addComponent(offerCounterpartyValue, 1, 1);
		mainInfo.addComponent(Counterparty, 0, 3);
		mainInfo.addComponent(CounterpartyValue, 1, 3);
		mainInfo.addComponent(Scounterparty, 0, 5);
		mainInfo.addComponent(SCounterpartyValue, 1, 5);
		mainInfo.addComponent(contractSignDueDateLabel,2, 5);
		mainInfo.addComponent(contractSignDueDateValue,3, 5);
		mainInfo.addComponent(Icounterparty, 0, 2);
		mainInfo.addComponent(ICounterpartyValue, 1, 2);
		mainInfo.addComponent(regardCounterparty, 0, 4);
		mainInfo.addComponent(regardCounterpartyValue, 1, 4);
		mainInfo.addComponent(Broker, 4, 2);
		mainInfo.addComponent(BrokerValue, 5, 2);
		mainInfo.addComponent(ContractDate, 2, 1);
		mainInfo.addComponent(contractDateValue, 3, 1);
		mainInfo.addComponent(offerConfirmationDate, 2, 3);
		mainInfo.addComponent(offerConfirmationDateValue, 3, 3);
		mainInfo.addComponent(createDateLabel, 4, 3);
		mainInfo.addComponent(createDateValue, 5, 3);
		mainInfo.addComponent(ContractType, 4, 1);
		mainInfo.addComponent(contractTypeValue, 5, 1);
		mainInfo.addComponent(CounterpartyRef, 4, 4);
		mainInfo.addComponent(CounterpartyRefValue, 5, 4);
		mainInfo.addComponent(Trader, 2, 2);
		mainInfo.addComponent(TraderValue, 3, 2);
		mainInfo.addComponent(OperationUser, 4, 5);
		mainInfo.addComponent(OperationUserValue, 5, 5);
		mainInfo.addComponent(PaymentTerms, 0, 6);
		mainInfo.addComponent(PaymentTermsValue, 1, 6);
		mainInfo.addComponent(paymentDueDate, 2, 6);
		mainInfo.addComponent(paymentDueDateLayout, 3, 6);
		mainInfo.addComponent(ciqDueDateLabel, 4, 6);
		mainInfo.addComponent(ciqLayout, 5, 6);
		
		if(contract.getContractTypeId()!=null) {
			if (contract.getContractTypeId().getName().startsWith("LTC")) {
				mainInfo.removeComponent(2, 4);
				mainInfo.removeComponent(3, 4);
				mainInfo.addComponent(LongTermContract, 2, 4);
				mainInfo.addComponent(longTermContractValue, 3, 4);
			}else if(contract.getContractTypeId().getName().startsWith("LC Agency")) {
				mainInfo.removeComponent(2, 4);
				mainInfo.removeComponent(3, 4);
				mainInfo.addComponent(lcAgentLabel, 2, 4);
				mainInfo.addComponent(lcAgentValue, 3, 4);
			}else {
				mainInfo.removeComponent(2, 4);
				mainInfo.removeComponent(3, 4);
			}
		}

		// ****************************** Line 8 *****************************
		Label signedDate = new Label(StringConstants.SIGNED_DATE + ":");
		signedDate.addStyleName("erp-form-label");
		mainInfo.addComponent(signedDate, 0, 7);
		signedDateValue = new DateField();
		signedDateValue.addStyleName("erp-form-control");
		signedDateValue.setValue(contract.getSignedDate());
		mainInfo.addComponent(signedDateValue, 1, 7);
		
		
		Label commissionRate = new Label(StringConstants.commission_rate + ":");
		commissionRate.addStyleName("erp-form-label");
		mainInfo.addComponent(commissionRate, 2, 7);
		commissionRateValue = new TextField();
		commissionRateValue.addStyleName("erp-form-control");
		commissionRateValue.setValue(contract.getCommissionRate());
		mainInfo.addComponent(commissionRateValue, 3, 7);
		
		Label oblReturnDate = new Label("OBL Return After NOR" + ":");
		oblReturnDate.addStyleName("erp-form-label");
		mainInfo.addComponent(oblReturnDate, 4, 7);
		HorizontalLayout oblLayout = new HorizontalLayout();
		oblReturnDateValue = new TextField();
		oblReturnDateValue.addStyleName("erp-form-control");
		oblReturnDateValue.setValue(contract.getOblReturnDate()==null?"30":contract.getOblReturnDate());
		oblLayout.addComponent(oblReturnDateValue);
		Label days = new Label(" days");
		oblLayout.addComponent(days);
		mainInfo.addComponent(oblLayout, 5, 7);
		
		// ****************************** Line 9 *****************************
		// Payment Terms Remarks
		Label paymentTermsRemarksLabel = new Label(StringConstants.PAYMENT_TERMS_REMARKS + ":");
		paymentTermsRemarksLabel.addStyleName("erp-form-label");
		mainInfo.addComponent(paymentTermsRemarksLabel, 0, 8);

		paymentTermsRemarksValue = new TextArea();
		paymentTermsRemarksValue.setHeight("60px");
		paymentTermsRemarksValue.setWidth("100%");
		if (contract.getPaymentTermsRemarks() != null && !contract.getPaymentTermsRemarks().equals(""))
			paymentTermsRemarksValue.setValue(contract.getPaymentTermsRemarks());
		// paymentTermsRemarksValue.addStyleName("erp-form-control");
		mainInfo.addComponent(paymentTermsRemarksValue, 1, 8, 5, 8);

		// ****************************** Line 10 *****************************
		// Additional Remarks
		Label additionalRemarksLabel = new Label(StringConstants.ADDITIONAL_REMARKS + ":");
		additionalRemarksLabel.addStyleName("erp-form-label");
		mainInfo.addComponent(additionalRemarksLabel, 0, 9);

		additionalRemarksValue = new TextArea();
		additionalRemarksValue.setHeight("60px");
		additionalRemarksValue.setWidth("100%");
		if (contract.getAdditionalRemarks() != null && !contract.getAdditionalRemarks().equals(""))
			additionalRemarksValue.setValue(contract.getAdditionalRemarks());
		// additionalRemarksValue.addStyleName("erp-form-control");
		mainInfo.addComponent(additionalRemarksValue, 1, 9, 5, 9);
		
		//
		signer = new Label(StringConstants.SIGNER + ":");
		signer.addStyleName("erp-form-label");
		signer.setVisible(false);
		mainInfo.addComponent(signer, 0, 10);

		signerValue = new TextField();
		signerValue.setVisible(false);
		if (contract.getSigner() != null && !contract.getSigner().equals(""))
			signerValue.setValue(contract.getSigner());
		mainInfo.addComponent(signerValue, 1, 10);
						
		//
		contractLanguage = new Label(StringConstants.CONTRACT_LANGUAGE + ":");
		contractLanguage.addStyleName("erp-form-label");
		contractLanguage.setVisible(false);
		mainInfo.addComponent(contractLanguage, 2, 10);

		contractLanguageValue = new TextField();
		contractLanguageValue.setVisible(false);
		if (contract.getContractLanguage() != null && !contract.getContractLanguage().equals(""))
			contractLanguageValue.setValue(contract.getContractLanguage());
		mainInfo.addComponent(contractLanguageValue, 3, 10);
		
		//
		applicableLaw = new Label(StringConstants.APPLICABLE_LAW + ":");
		applicableLaw.addStyleName("erp-form-label");
		applicableLaw.setVisible(false);
		mainInfo.addComponent(applicableLaw, 4, 10);

		applicableLawValue = new TextField();
		applicableLawValue.setVisible(false);
		if (contract.getApplicableLaw() != null && !contract.getApplicableLaw().equals(""))
			applicableLawValue.setValue(contract.getApplicableLaw());
		mainInfo.addComponent(applicableLawValue, 5, 10);
		
		//
		arbitrationPlace = new Label(StringConstants.ARBITRATION_PLACE + ":");
		arbitrationPlace.addStyleName("erp-form-label");
		arbitrationPlace.setVisible(false);
		mainInfo.addComponent(arbitrationPlace, 0, 11);

		arbitrationPlaceValue = new TextField();
		arbitrationPlaceValue.setVisible(false);
		if (contract.getArbitrationPlace() != null && !contract.getArbitrationPlace().equals(""))
			arbitrationPlaceValue.setValue(contract.getArbitrationPlace());
		mainInfo.addComponent(arbitrationPlaceValue, 1, 11);
		
		if(contract.getProfitCenter().getCostCenterCode().equals("1010406")) {
			signer.setVisible(true);
			signerValue.setVisible(true);
			contractLanguage.setVisible(true);
			contractLanguageValue.setVisible(true);
			applicableLaw.setVisible(true);
			applicableLawValue.setVisible(true);
			arbitrationPlace.setVisible(true);
			arbitrationPlaceValue.setVisible(true);
		}

		
		boolean visible = contract.getProfitCenter().getName().equals("Nickel Ore");
		signerLabel.setVisible(visible);
		signerValue.setVisible(visible);
		contractLanguageLabel.setVisible(visible);
		contractLanguageValue.setVisible(visible);
		applicableLawLabel.setVisible(visible);
		applicableLawValue.setVisible(visible);
		arbitrationPlaceLabel.setVisible(visible);
		arbitrationPlaceValue.setVisible(visible);
		
		
		if (contract.getStatusId().getId() == ItemConstants.CONTRACT_STATUS_ContractConfirmed) {
			roleValue.setEnabled(false);
			contractDateValue.setEnabled(true);
			offerCounterpartyValue.setEnabled(false);
			CounterpartyValue.setEnabled(false);
			SCounterpartyValue.setEnabled(false);
			ICounterpartyValue.setEnabled(false);
			regardCounterpartyValue.setEnabled(false);
			BrokerValue.setEnabled(false);
			offerConfirmationDateValue.setEnabled(false);
			createDateValue.setEnabled(false);
			contractTypeValue.setEnabled(false);
			longTermContractValue.setEnabled(false);
			CounterpartyRefValue.setEnabled(true);
			ciqDueDateValue.setEnabled(false);
			TraderValue.setEnabled(false);
			paymentDueDateLayout.setEnabled(false);
			signedDateValue.setEnabled(false);
			paymentTermsRemarksValue.setEnabled(true);
			PaymentTermsValue.setEnabled(false);
			// strategyValue.setEnabled(false);
			additionalRemarksValue.setEnabled(true);
			signerValue.setEnabled(false);
			contractLanguageValue.setEnabled(false);
			applicableLawValue.setEnabled(false);
			arbitrationPlaceValue.setEnabled(false);
			commissionRateValue.setEnabled(false);
			oblReturnDateValue.setEnabled(false);
		} else if (contract.getStatusId().getId() == ItemConstants.CONTRACT_STATUS_AMEND) {
			signedDateValue.setEnabled(false);
			signerValue.setEnabled(false);
			contractLanguageValue.setEnabled(false);
			applicableLawValue.setEnabled(false);
			arbitrationPlaceValue.setEnabled(false);
		} else {
			roleValue.setEnabled(false);
			contractDateValue.setEnabled(true);
			CounterpartyValue.setEnabled(true);
			offerCounterpartyValue.setEnabled(true);
			SCounterpartyValue.setEnabled(true);
			ICounterpartyValue.setEnabled(true);
			regardCounterpartyValue.setEnabled(true);
			BrokerValue.setEnabled(true);
			offerConfirmationDateValue.setEnabled(true);
			createDateValue.setEnabled(false);
			contractTypeValue.setEnabled(true);
			longTermContractValue.setEnabled(true);
			CounterpartyRefValue.setEnabled(true);
			ciqDueDateValue.setEnabled(true);
			TraderValue.setEnabled(true);
			paymentDueDateLayout.setEnabled(true);
			PaymentTermsValue.setEnabled(true);
			// strategyValue.setEnabled(true);
			signedDateValue.setEnabled(false);
			additionalRemarksValue.setEnabled(true);
			paymentTermsRemarksValue.setEnabled(true);
			signerValue.setEnabled(true);
			contractLanguageValue.setEnabled(true);
			applicableLawValue.setEnabled(true);
			arbitrationPlaceValue.setEnabled(true);
			commissionRateValue.setEnabled(true);
			oblReturnDateValue.setEnabled(true);
		}

		// 删除所有自定义容器头部组件
		// operation.removeAllComponents();
		mainInfoPanel.removeAllHeaderComponents();

		// 提交编辑
		Submit = new Button(StringConstants.SAVE);
		Submit.addStyleName("erp-btn erp-dark");

		// 取消编辑
		Cancel = new ConfirmButton(StringConstants.CANCEL, StringConstants.CONFIRM_CANCEL);
		Cancel.addStyleName("erp-btn erp-secondary");

		// operation.addComponent(Submit);
		mainInfoPanel.addHeaderComponents(Submit);
		// operation.addComponent(Cancel);
		mainInfoPanel.addHeaderComponents(Cancel);
		// operation.setComponentAlignment(Submit, Alignment.MIDDLE_LEFT);
		// operation.setComponentAlignment(Cancel, Alignment.MIDDLE_LEFT);
		mainInfoPanel.addBottomComponents(commAdd, "left");
		// 恢复
		// BeanUtils.copyProperties(tmpContract, this.contract);

		initEvent();

	}

	private void initEvent() {
		Submit.addClickListener(e -> {
			if (!check())
				return;
			// 保存主项信息
			UpdateMainInfo();
			mainInfoLayout.removeAllComponents();
			buildMainInfo();
			initDate(contract);
			mainInfoPanel.removeAllHeaderComponents();
			mainInfoPanel.addHeaderComponents(Edit);
			mainInfoPanel.addHeaderComponents(amend);
			mainInfoPanel.addHeaderComponents(amendPost);
			mainInfoPanel.addHeaderComponents(amendCancel);
			mainInfoPanel.addHeaderComponents(ConSubmit);
			mainInfoPanel.addHeaderComponents(ConCancel);
			mainInfoPanel.addHeaderComponents(StatusSigned);
			mainInfoPanel.addHeaderComponents(cancelPost);
			mainInfoPanel.addHeaderComponents(reOpen);			
			mainInfoPanel.addHeaderComponents(StatusFulfilled);
			mainInfoPanel.addHeaderComponents(StatusClosed);
			mainInfoPanel.addHeaderComponents(terminated);
			mainInfoPanel.addHeaderComponents(hedged);
			mainInfoPanel.addHeaderComponents(sendToPSUBtn);
			
			//mainInfoPanel.addHeaderComponents(addOtherCost);
			
			mainInfoPanel.addBottomComponents(commAdd, "left");
		});

		Cancel.addClickListener(e -> {
			mainInfoLayout.removeAllComponents();
			buildMainInfo();
			initDate(contract);
			mainInfoPanel.removeAllHeaderComponents();
			mainInfoPanel.addHeaderComponents(Edit);
			mainInfoPanel.addHeaderComponents(amend);
			mainInfoPanel.addHeaderComponents(amendPost);
			mainInfoPanel.addHeaderComponents(amendCancel);
			mainInfoPanel.addHeaderComponents(ConSubmit);
			mainInfoPanel.addHeaderComponents(ConCancel);
			mainInfoPanel.addHeaderComponents(StatusSigned);
			mainInfoPanel.addHeaderComponents(cancelPost);
			mainInfoPanel.addHeaderComponents(reOpen);
			mainInfoPanel.addHeaderComponents(StatusFulfilled);
			mainInfoPanel.addHeaderComponents(StatusClosed);
			mainInfoPanel.addHeaderComponents(terminated);
			mainInfoPanel.addHeaderComponents(hedged);
			mainInfoPanel.addHeaderComponents(sendToPSUBtn);
			
			mainInfoPanel.addBottomComponents(commAdd, "left");
		});

		offerCounterpartyValue.addValueChangeListener(e -> {
			Company company = (Company) offerCounterpartyValue.getValue();
			if (company != null) {
				CounterpartyValue.setValue(company);
			}
		});

		CounterpartyValue.addValueChangeListener(e -> {
			Company company = (Company) CounterpartyValue.getValue();
			if (company != null) {
				SCounterpartyValue.setValue(company);
			}
		});

		SCounterpartyValue.addValueChangeListener(e -> {
			Company company = (Company) SCounterpartyValue.getValue();
			if (company != null) {
				ICounterpartyValue.setValue(company);
			}
		});
	}

	private boolean check() {
		if (roleValue.getValue() == null || roleValue.getValue().equals("")) {
			NotificationUtil.error("Role can not be null");
			return false;
		}
		if (CounterpartyValue.getValue() == null || CounterpartyValue.getValue().equals("")) {
			NotificationUtil.error("Contract Counterparyt can not be null");
			return false;
		}
		if (regardCounterpartyValue.getValue() == null || regardCounterpartyValue.getValue().equals("")) {
			NotificationUtil.error("Regards Counterparyt can not be null");
			return false;
		}
		if (contractTypeValue.getValue() == null || contractTypeValue.getValue().equals("")) {
			NotificationUtil.error("Contract Type can not be null");
			return false;
		}

		Item type = (Item) contractTypeValue.getValue();
		if (type!=null && type.getName().startsWith("LTC")) {
			if (longTermContractValue.getValue() == null) {
				NotificationUtil.error("Long Term Contract can not be null");
				return false;
			}
		}

		if(ciqDueDateValue.getValue()==null){
			NotificationUtil.error("CIQ Due Date can not be null");
			return false;
		}
		
		if (TraderValue.getValue() == null || TraderValue.getValue().equals("")) {
			NotificationUtil.error("Trader can not be null");
			return false;
		}

		if (OperationUserValue.getValue() == null || OperationUserValue.getValue().equals("")) {
			NotificationUtil.error("Operation User can not be null");
			return false;
		}
		if (PaymentTermsValue.getValue() == null || PaymentTermsValue.getValue().equals("")) {
			NotificationUtil.error("PaymentTermsValue can not be null");
			return false;
		}

		//
		if (paymentDueDatePre.getValue()==null || (paymentDueDatePre.getValue().equals("DD") && paymentDueDateDte.getValue() == null)
				|| (!paymentDueDatePre.getValue().equals("DD") && paymentDueDateTxt.getValue().equals(""))) {
			NotificationUtil.error(paymentDueDate.getValue() + " can not be null.");
			return false;
		}

		return true;
	}

	// 更新主信息
	private void UpdateMainInfo() {

		SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
		contract.setRoleId((Item) roleValue.getValue());
		contract.setContractDate(contractDateValue.getValue());
		contract.setContractTypeId((Item) contractTypeValue.getValue());
		contract.setCounterpartyId((Company) CounterpartyValue.getValue());
		contract.setRegardCounterpartyId((Company) regardCounterpartyValue.getValue());
		contract.setTraderId((User) TraderValue.getValue());
		contract.setOperationUserId((User) OperationUserValue.getValue());
		contract.setPaymentTermId((Item) PaymentTermsValue.getValue());
		contract.setUpdateBy(getCurrentUser());
		contract.setUpdateTime(new Date());
		contract.setContractSignDeadline(contractSignDueDateValue.getValue());

		Item type = (Item) contractTypeValue.getValue();

		if (type.getName().startsWith("LTC")) {
			contract.setLongTermContract((LongTermContract) longTermContractValue.getValue());
		} else {
			contract.setLongTermContract(null);
		}
		
		if (type.getName().startsWith("LC Agency")) {
			contract.setLcAgent((Company) lcAgentValue.getValue());
		} else {
			contract.setLcAgent(null);
		}

		contract.setOfferConfirmationDate(offerConfirmationDateValue.getValue());

		if (SCounterpartyValue.getValue() == null)
			contract.setShipCounterpartyId(null);
		else
			contract.setShipCounterpartyId((Company) SCounterpartyValue.getValue());

		if (ICounterpartyValue.getValue() == null)
			contract.setInvoiceCounterpartyId(null);
		else
			contract.setInvoiceCounterpartyId((Company) ICounterpartyValue.getValue());

		if (BrokerValue.getValue() == null)
			contract.setBroker(null);
		else
			contract.setBroker((Company) BrokerValue.getValue());

		if (CounterpartyRefValue.getValue().equals(""))
			contract.setCounterpartyRef(null);
		else
			contract.setCounterpartyRef(CounterpartyRefValue.getValue());

		if(paymentDueDatePre.getValue()==null||paymentDueDatePre.getValue().equals("")){
			contract.setPaymentDueDate(null);
		}else if (paymentDueDatePre.getValue().equals("DD")&&paymentDueDateDte.getValue()!=null) {
			contract.setPaymentDueDate(paymentDueDatePre.getValue() + sdf.format(paymentDueDateDte.getValue()));
		}else if(paymentDueDateTxt.getValue()!=null){
			contract.setPaymentDueDate(paymentDueDatePre.getValue() + paymentDueDateTxt.getValue());
		}

		if (PaymentTermsValue.getValue() != null)
			contract.setPaymentTermId((Item) PaymentTermsValue.getValue());

		if (additionalRemarksValue.getValue() == null || additionalRemarksValue.getValue().equals(""))
			contract.setAdditionalRemarks(null);
		else
			contract.setAdditionalRemarks(additionalRemarksValue.getValue());
		//
		if(signerValue.getValue()==null||signerValue.getValue().equals("")) {
			contract.setSigner(null);
		}else {
			contract.setSigner(signerValue.getValue());
		}
		//
		if(contractLanguageValue.isEmpty()) {
			contract.setContractLanguage(null);;
		}else {
			contract.setContractLanguage(contractLanguageValue.getValue());
		}
		//
		if(applicableLawValue.isEmpty()) {
			contract.setApplicableLaw(null);
		}else {
			contract.setApplicableLaw(applicableLawValue.getValue());
		}
		//
		if(arbitrationPlaceValue.isEmpty()) {
			contract.setArbitrationPlace(null);
		}else {
			contract.setArbitrationPlace(arbitrationPlaceValue.getValue());
		}
		
		contract.setOblReturnDate(oblReturnDateValue.getValue());
		
		//
		if (offerCounterpartyValue.getValue() == null)
			contract.setOfferCounterparty(null);
		else
			contract.setOfferCounterparty((Company) offerCounterpartyValue.getValue());

		if (ciqDueDateValue.getValue() != null && !ciqDueDateValue.getValue().equals(""))
			contract.setCiqDueDate(Integer.parseInt(ciqDueDateValue.getValue()));
		else
			contract.setCiqDueDate(null);

		if (paymentTermsRemarksValue.getValue() != null || !paymentTermsRemarksValue.getValue().equals(""))
			contract.setPaymentTermsRemarks(paymentTermsRemarksValue.getValue());
		else
			contract.setPaymentTermsRemarks(null);

		contract.setSignedDate(signedDateValue.getValue());
		
		contract.setCommissionRate(commissionRateValue.getValue());

		contractService.save(contract);

	}

	// 主项Label显示的页面
	private void buildMainInfo() {

		mainInfoLayout.removeAllComponents();

		HorizontalLayout mainLayout = new HorizontalLayout();
		mainLayout.setSpacing(true);
		mainLayout.setWidth("100%");
		mainInfoLayout.addComponent(mainLayout);

		// 自定义容器
		mainInfoPanel = new ERPPanel();
		mainInfoPanel.setHeader(StringConstants.Main_Detail);
		mainLayout.addComponent(mainInfoPanel);
		mainLayout.setExpandRatio(mainInfoPanel, 3.0f);

		// gridview
		GridLayout mainInfo = new GridLayout(6, 11);
		mainInfo.setColumnExpandRatio(0, 1f);
		mainInfo.setColumnExpandRatio(1, 1.5f);
		mainInfo.setColumnExpandRatio(2, 1f);
		mainInfo.setColumnExpandRatio(3, 1.5f);
		mainInfo.setColumnExpandRatio(4, 1f);
		mainInfo.setColumnExpandRatio(5, 1.5f);
		mainInfo.addStyleName("erp-form-view");
		mainInfo.setWidth("100%");
		// mainInfo.setSpacing(true);
		mainInfoPanel.addBodyContent(mainInfo);
		// *********************** Line 1 **************************************
		// Contract Reference
		Label ContractReference = new Label(StringConstants.CONTRACT_REFERENCEE + ":");
		ContractReference.addStyleName("erp-control-label");
		refName = new Label();
		refName.addStyleName("erp-form-control");

		// Role
		Label Role = new Label(StringConstants.CONTRACT_BUY_SELL + ":");
		Role.addStyleName("erp-control-label");
		role = new Label();
		role.addStyleName("erp-form-control");

		// Status
		Label Status = new Label(StringConstants.CONTRACT_STATUS + ":");
		Status.addStyleName("erp-control-label");
		status = new Label();
		status.addStyleName("erp-form-control");

		// updateBy
		Label updateByLab = new Label(StringConstants.CONTRACT_UPDATE_BY + ":");
		updateByLab.addStyleName("erp-control-label");
		updateBy = new Label();
		updateBy.addStyleName("erp-form-control");

		// *********************** Line 2 **************************************

		// Offer Counterparty
		Label OfferCounterparty = new Label(StringConstants.CONTRACT_OFFER_COUNTERPARTY + ":");
		OfferCounterparty.addStyleName("erp-control-label");
		offerCounterparty = new Label();
		offerCounterparty.addStyleName("erp-form-control");

		// Contract Counterparty
		Label Counterparty = new Label(StringConstants.CONTRACT_COUNTERPARTY + ":");
		Counterparty.addStyleName("erp-control-label");
		counterparty = new Label();
		counterparty.addStyleName("erp-form-control");

		// LC issuer
		Scounterparty = new Label();
		Scounterparty.addStyleName("erp-control-label");
		scounterparty = new Label();
		scounterparty.addStyleName("erp-form-control");

		// *********************** Line 3 **************************************
		// Settlement Counterparty
		Label Icounterparty = new Label(StringConstants.SETTLEMENT_COUNTERPARTY + ":");
		Icounterparty.addStyleName("erp-control-label");
		icounterparty = new Label();
		icounterparty.addStyleName("erp-form-control");

		// Regard as Counterparty
		Label RegardCounterparty = new Label(StringConstants.REGARD_AS_COUNTERPARY + ":");
		RegardCounterparty.addStyleName("erp-control-label");
		regardCounterparty = new Label();
		regardCounterparty.addStyleName("erp-form-control");

		// Broker
		Label Broker = new Label(StringConstants.BROKER + ":");
		Broker.addStyleName("erp-control-label");
		broker = new Label();
		broker.addStyleName("erp-form-control");

		// *********************** Line 4 **************************************
		// Contract Date
		Label ContractDate = new Label(StringConstants.CONTRACT_DATE + ":");
		ContractDate.addStyleName("erp-control-label");
		contractDate = new Label();
		contractDate.addStyleName("erp-form-control");

		Label OfferConfirmationDate = new Label(StringConstants.OFFER_CONFIRMATION_DATE + ":");
		// OfferConfirmationDate.setVisible(false);
		OfferConfirmationDate.addStyleName("erp-control-label");

		offerConfirmationDate = new Label();
		// offerConfirmationDate.setVisible(false);
		offerConfirmationDate.addStyleName("erp-form-control");

		Label contractSignDueDateLabel = new Label(StringConstants.CONTRACT_DEADLINE + ":");
		contractSignDueDateLabel.addStyleName("erp-control-label");
		contractSignDueDateLabel.setSizeFull();
		contractSignDueDate = new Label();
		contractSignDueDate.addStyleName("erp-form-control");

		// *********************** Line 5 **************************************
		// Contract Type
		Label ContractType = new Label(StringConstants.CONTRACT_TYPE + ":");
		ContractType.addStyleName("erp-control-label");
		contractType = new Label();
		contractType.addStyleName("erp-form-control");

		LongTermContract = new Label("　");
		LongTermContract.addStyleName("erp-control-label");
		longTermContract = new Label();
		longTermContract.addStyleName("erp-form-control");

		// Counterparty Ref
		Label CounterpartyRef = new Label(StringConstants.COUNTERPARY_REF + ":");
		CounterpartyRef.addStyleName("erp-control-label");
		counterpartyRef = new Label();
		counterpartyRef.addStyleName("erp-form-control");

		// CIQ Due Date
		Label CiqDueDateLabel = new Label(StringConstants.CIQ_DUE_DATE_AFTER_NOR + ":");
		CiqDueDateLabel.addStyleName("erp-control-label");

		/* 水平布局 */
		ciqDueDateLabel = new Label();
		ciqDueDateLabel.addStyleName("erp-form-control");

		// *********************** Line 6 **************************************
		// Trader
		Label Trader = new Label(StringConstants.TRADER + ":");
		Trader.addStyleName("erp-control-label");
		trader = new Label();
		trader.addStyleName("erp-form-control");

		// Cost Center
		Label CostCenter = new Label(StringConstants.INT_BU + ":");
		CostCenter.addStyleName("erp-control-label");
		costCenter = new Label();
		costCenter.addStyleName("erp-form-control");
		
		Label createDateLabel = new Label(StringConstants.Creat_Date + ":");
		createDateLabel.addStyleName("erp-control-label");
		createDateLabel.setSizeFull();
		createDate = new Label();
		createDate.addStyleName("erp-form-control");

		// Operation User
		Label OperationUser = new Label(StringConstants.OPERATION_USERR + ":");
		OperationUser.addStyleName("erp-control-label");
		operationUser = new Button();
		operationUser.addStyleName("link erp-txt-blue");

		// *********************** Line 7 **************************************
		// Payment Terms
		Label PaymentTerms = new Label(StringConstants.PAYMENT_TERMS + ":");
		PaymentTerms.addStyleName("erp-control-label");
		paymentTerm = new Label();
		paymentTerm.addStyleName("erp-form-control");

		// PaymentDueDate
		PaymentDueDate = new Label();
		PaymentDueDate.addStyleName("erp-control-label");
		paymentDueDate = new Label();
		paymentDueDate.addStyleName("erp-form-control");

		mainInfo.addComponent(ContractReference, 0, 0);
		mainInfo.addComponent(refName, 1, 0);
		mainInfo.addComponent(Role, 2, 0);
		mainInfo.addComponent(role, 3, 0);

		mainInfo.addComponent(OfferCounterparty, 0, 1);
		mainInfo.addComponent(offerCounterparty, 1, 1);

		mainInfo.addComponent(Counterparty, 0, 3);
		mainInfo.addComponent(counterparty, 1, 3);
		mainInfo.addComponent(RegardCounterparty, 0, 4);
		mainInfo.addComponent(regardCounterparty, 1, 4);

		mainInfo.addComponent(Scounterparty, 0, 5);
		mainInfo.addComponent(scounterparty, 1, 5);
		mainInfo.addComponent(Icounterparty, 0, 2);
		mainInfo.addComponent(icounterparty, 1, 2);

		mainInfo.addComponent(Broker, 4, 2);
		mainInfo.addComponent(broker, 5, 2);
		mainInfo.addComponent(ContractDate, 2, 1);
		mainInfo.addComponent(contractDate, 3, 1);
		mainInfo.addComponent(OfferConfirmationDate, 2, 3);
		mainInfo.addComponent(offerConfirmationDate, 3, 3);
		mainInfo.addComponent(contractSignDueDateLabel, 4, 3);
		mainInfo.addComponent(contractSignDueDate, 5, 3);
		mainInfo.addComponent(ContractType, 4, 1);
		mainInfo.addComponent(contractType, 5, 1);
		mainInfo.addComponent(LongTermContract, 2, 4);
		mainInfo.addComponent(longTermContract, 3, 4);
		mainInfo.addComponent(CounterpartyRef, 4, 4);
		mainInfo.addComponent(counterpartyRef, 5, 4);
		mainInfo.addComponent(Trader, 2, 2);
		mainInfo.addComponent(trader, 3, 2);

		mainInfo.addComponent(PaymentTerms, 4, 0);
		mainInfo.addComponent(paymentTerm, 5, 0);
		mainInfo.addComponent(PaymentDueDate, 2, 5);
		mainInfo.addComponent(paymentDueDate, 3, 5);
		mainInfo.addComponent(CiqDueDateLabel, 4, 5);
		mainInfo.addComponent(ciqDueDateLabel, 5, 5);

		// *********************** Line 8 **************************************
		Label signedDate = new Label(StringConstants.SIGNED_DATE + ":");
		signedDate.addStyleName("erp-control-label");
		mainInfo.addComponent(signedDate, 0, 6);
		signedDateLabel = new Label();
		signedDateLabel.addStyleName("erp-form-control");
		mainInfo.addComponent(signedDateLabel, 1, 6);
		
		Label commissionRate = new Label(StringConstants.commission_rate + ":");
		commissionRate.addStyleName("erp-control-label");
		mainInfo.addComponent(commissionRate, 2, 6);
		commissionRateLabel = new Label();
		commissionRateLabel.addStyleName("erp-form-control");
		mainInfo.addComponent(commissionRateLabel, 3, 6);
		
		Label oblReturnDate = new Label("OBL Return After NOR" + ":");
		oblReturnDate.addStyleName("erp-control-label");
		mainInfo.addComponent(oblReturnDate, 4, 6);
		oblReturnDateLabel = new Label();
		oblReturnDateLabel.addStyleName("erp-form-control");
		mainInfo.addComponent(oblReturnDateLabel, 5, 6);

		// *********************** Line 9 **************************************
		// Payment Terms Remarks
		Label PaymentTermsRemarksLabel = new Label(StringConstants.PAYMENT_TERMS_REMARKS + ":");
		PaymentTermsRemarksLabel.addStyleName("erp-control-label");
		mainInfo.addComponent(PaymentTermsRemarksLabel, 0, 7);
		paymentTermsRemarksLabel = new Label();
		paymentTermsRemarksLabel.addStyleName("erp-form-control");
		mainInfo.addComponent(paymentTermsRemarksLabel, 1, 7, 5, 7);

		// *********************** Line 10 ************************************
		// Additional Remarks
		Label AdditionalRemarksLabel = new Label(StringConstants.ADDITIONAL_REMARKS + ":");
		AdditionalRemarksLabel.addStyleName("erp-control-label");
		mainInfo.addComponent(AdditionalRemarksLabel, 0, 8);
		additionalRemarksLabel = new Label();
		additionalRemarksLabel.addStyleName("erp-form-control");
		mainInfo.addComponent(additionalRemarksLabel, 1, 8, 5, 8);
		//
		SignerLabel = new Label(StringConstants.SIGNER + ":");
		SignerLabel.addStyleName("erp-control-label");
		mainInfo.addComponent(SignerLabel, 0, 9);
		signerLabel = new Label();
		signerLabel.addStyleName("erp-form-control");
		mainInfo.addComponent(signerLabel, 1, 9);
		//
		ContractLanguageLabel = new Label(StringConstants.CONTRACT_LANGUAGE + ":");
		ContractLanguageLabel.addStyleName("erp-control-label");
		mainInfo.addComponent(ContractLanguageLabel, 2, 9);
		contractLanguageLabel = new Label();
		contractLanguageLabel.addStyleName("erp-form-control");
		mainInfo.addComponent(contractLanguageLabel, 3,9);
		//
		ApplicableLawLabel = new Label(StringConstants.APPLICABLE_LAW + ":");
		ApplicableLawLabel.addStyleName("erp-control-label");
		mainInfo.addComponent(ApplicableLawLabel, 4, 9);
		applicableLawLabel = new Label();
		applicableLawLabel.addStyleName("erp-form-control");
		mainInfo.addComponent(applicableLawLabel, 5,9);
		//
		ArbitrationPlaceLabel = new Label(StringConstants.ARBITRATION_PLACE + ":");
		ArbitrationPlaceLabel.addStyleName("erp-control-label");
		mainInfo.addComponent(ArbitrationPlaceLabel, 0, 10);
		arbitrationPlaceLabel = new Label();
		arbitrationPlaceLabel.addStyleName("erp-form-control");
		mainInfo.addComponent(arbitrationPlaceLabel, 1,10, 5, 10);		
		
		// ...................................
		// 自定义容器
		ERPPanel basicInfoPanel = new ERPPanel();
		basicInfoPanel.setHeader(StringConstants.Main_BASIC_INFO);
		mainLayout.addComponent(basicInfoPanel);
		mainLayout.setExpandRatio(basicInfoPanel, 1.0f);
		// gridview
		GridLayout basicInfo = new GridLayout(2, 6);
		basicInfo.addStyleName("erp-form-view");
		basicInfo.setWidth("100%");
		basicInfo.setColumnExpandRatio(0, 1f);
		basicInfo.setColumnExpandRatio(1, 1.5f);

		basicInfoPanel.addBodyContent(basicInfo);

		basicInfo.addComponent(Status, 0, 0);
		basicInfo.addComponent(status, 1, 0);

		basicInfo.addComponent(OperationUser, 0, 1);
		basicInfo.addComponent(operationUser, 1, 1);

		// profitCenter
		Label profitCenter = new Label(StringConstants.ProfitCenter + ":");
		profitCenter.addStyleName("erp-control-label");
		profitCenterLabel = new Label();
		profitCenterLabel.addStyleName("erp-form-control");

		basicInfo.addComponent(profitCenter, 0, 2);
		basicInfo.addComponent(profitCenterLabel, 1, 2);

		basicInfo.addComponent(CostCenter, 0, 3);
		basicInfo.addComponent(costCenter, 1, 3);

		basicInfo.addComponent(createDateLabel, 0, 4);
		basicInfo.addComponent(createDate, 1, 4);

		basicInfo.addComponent(updateByLab, 0, 5);
		basicInfo.addComponent(updateBy, 1, 5);
	}

	// 初始化数据
	@SuppressWarnings("unchecked")
	public void initDate(Contract initContract) {
		this.contract = initContract;
		this.amendContract = null;

		// Amend状态的合同 需要从数据库中重新取得最新的信息,防止修改后 直接显示修改效果
		if (contract.getStatusId().getId() == ItemConstants.CONTRACT_STATUS_ContractAmend
				|| contract.getStatusId().getId() == ItemConstants.CONTRACT_STATUS_ContractAmendPost
				|| contract.getStatusId().getId() == ItemConstants.CONTRACT_STATUS_ContractAmendReject) {
			this.amendContract = contractAmendService.findLatestAmend(contract.getId());
		}

		mainInfoLayout.removeAllComponents();
		buildMainInfo();
		mainInfoPanel.removeAllHeaderComponents();
		mainInfoPanel.addHeaderComponents(Edit);
		mainInfoPanel.addHeaderComponents(amend);
		mainInfoPanel.addHeaderComponents(amendPost);
		mainInfoPanel.addHeaderComponents(cancelPost);
		mainInfoPanel.addHeaderComponents(reOpen);
		mainInfoPanel.addHeaderComponents(amendCancel);
		mainInfoPanel.addHeaderComponents(ConSubmit);
		mainInfoPanel.addHeaderComponents(ConCancel);
		mainInfoPanel.addHeaderComponents(StatusSigned);
		mainInfoPanel.addHeaderComponents(StatusFulfilled);
		mainInfoPanel.addHeaderComponents(StatusClosed);
		mainInfoPanel.addHeaderComponents(terminated);
		mainInfoPanel.addHeaderComponents(hedged);
		mainInfoPanel.addHeaderComponents(sendToPSUBtn);
		
		mainInfoPanel.addBottomComponents(commAdd, "left");

		if (contract.getRoleId().getId() == ItemConstants.ITEM_ROLE_SELLER) {
			Scounterparty.setValue(StringConstants.LC_ISSUER + ":");
		} else {
			Scounterparty.setValue(StringConstants.LC_BENEFICIARY + ":");
		}

		//
		updateTable();
		// 初始化主项信息
		SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");

		refName.setValue(contract.getContractId());

		if (contract.getRoleId() != null)
			role.setValue(contract.getRoleId().getName());

		if (contract.getStatusId().getId() == ItemConstants.CONTRACT_STATUS_ContractCancel) {
			restoreSubmit.setVisible(true);
			restoreSubmit.addClickListener(e -> {
				ContractStatus draftStatus = new ContractStatus();
				draftStatus.setId(ItemConstants.CONTRACT_STATUS_ContractDraft);
				contract.setStatusId(draftStatus);
				contract.setUpdateBy(getCurrentUser());
				contract.setUpdateTime(new Date());
				contractService.save(contract);

				UI.getCurrent().getNavigator().navigateTo(ContractView.CONTRACT_VIEW);
				UI.getCurrent().getNavigator().getCurrentView();
			});
		} else {
			restoreSubmit.setVisible(false);
		}

		status.setValue(contract.getStatusId().getStatusName());
		counterpartyRef.setValue(contract.getCounterpartyRef());

		offerCounterparty.setContentMode(ContentMode.HTML);
		offerCounterparty.setValue(null);

		if (contract.getOfferCounterparty() != null) {
			String txt = contract.getOfferCounterparty().getCompanyName();
			if (amendContract != null) {
				if (amendContract.getOfferCounterparty() != null) {
					String amendTxt = amendContract.getOfferCounterparty().getCompanyName();
					offerCounterparty.setValue(this.getAmend(txt, amendTxt));
				} else {
					offerCounterparty.setValue(this.getAmend(txt, ""));
				}
			} else {
				offerCounterparty.setValue(txt);
			}
		}

		counterparty.setContentMode(ContentMode.HTML);
		counterparty.setValue(null);
		if (contract.getCounterpartyId() != null) {
			String txt = contract.getCounterpartyId().getCompanyName();
			if (amendContract != null) {
				String amendTxt = amendContract.getCounterpartyId().getCompanyName();
				counterparty.setValue(this.getAmend(txt, amendTxt));
			} else {
				counterparty.setValue(txt);
			}
		}
		// counterparty.setValue(contract.getCounterpartyId().getCompanyCode());

		scounterparty.setContentMode(ContentMode.HTML);
		scounterparty.setValue(null);
		if (contract.getShipCounterpartyId() != null) {
			String txt = contract.getShipCounterpartyId().getCompanyName();
			if (amendContract != null) {
				String amendTxt = amendContract.getShipCounterpartyId().getCompanyName();
				scounterparty.setValue(this.getAmend(txt, amendTxt));
			} else {
				scounterparty.setValue(txt);
			}
		}
		// scounterparty.setValue(contract.getShipCounterpartyId().getCompanyCode());

		icounterparty.setContentMode(ContentMode.HTML);
		icounterparty.setValue(null);
		if (contract.getInvoiceCounterpartyId() != null) {
			String txt = contract.getInvoiceCounterpartyId().getCompanyName();
			if (amendContract != null) {
				String amendTxt = amendContract.getInvoiceCounterpartyId().getCompanyName();
				icounterparty.setValue(this.getAmend(txt, amendTxt));
			} else {
				icounterparty.setValue(txt);
			}
		}
		// icounterparty.setValue(contract.getInvoiceCounterpartyId().getCompanyCode());

		regardCounterparty.setContentMode(ContentMode.HTML);
		regardCounterparty.setValue(null);
		if (contract.getRegardCounterpartyId() != null) {
			String txt = contract.getRegardCounterpartyId().getCompanyNameCn();
			if (amendContract != null && amendContract.getRegardCounterpartyId() != null) {
				String amendTxt = amendContract.getRegardCounterpartyId().getCompanyNameCn();
				regardCounterparty.setValue(this.getAmend(txt, amendTxt));

			} else {
				regardCounterparty.setValue(txt);
				if (StringUtils.isTrimEmpty(txt)) {
					regardCounterparty.setValue(contract.getRegardCounterpartyId().getCompanyNameCn());
				}
			}
			// regardCounterparty.setValue(contract.getRegardCounterpartyId().getCompanyNameCn());

		}

		broker.setContentMode(ContentMode.HTML);
		broker.setValue(null);
		if (contract.getBroker() != null) {

			String txt = contract.getBroker().getCompanyName();
			if (amendContract != null && amendContract.getBroker()!=null) {
				String amendTxt = amendContract.getBroker().getCompanyName();
				broker.setValue(this.getAmend(txt, amendTxt));
			} else {
				broker.setValue(txt);
			}

			// broker.setValue(contract.getBroker().getCompanyCode());
		}

		contractDate.setContentMode(ContentMode.HTML);
		contractDate.setValue(null);
		String txt = "";
		String amendTxt = "";
		if (contract.getContractDate() != null) {
			txt = sdf.format(contract.getContractDate());
		} else {
			txt = "";
		}

		if (amendContract != null && amendContract.getContractDate() != null) {
			amendTxt = sdf.format(amendContract.getContractDate());
		} else {
			amendTxt = "";
		}

		contractDate.setValue(getAmend(txt, amendTxt));

		offerConfirmationDate.setContentMode(ContentMode.HTML);

		if (contract.getOfferConfirmationDate() != null) {
			txt = sdf.format(contract.getOfferConfirmationDate());
		} else {
			txt = "";
		}

		if (amendContract != null && amendContract.getOfferConfirmationDate() != null) {
			amendTxt = sdf.format(amendContract.getOfferConfirmationDate());
		} else {
			amendTxt = "";
		}
		offerConfirmationDate.setValue(getAmend(txt, amendTxt));

		createDate.setValue("");
		if (contract.getCreateTime() != null) {
			createDate.setValue(sdf.format(contract.getCreateTime()));
		}
		
		txt = "";
		amendTxt = "";
		contractSignDueDate.setValue("");
		
		if(contract.getContractSignDeadline()!=null){
			txt = sdf.format(contract.getContractSignDeadline());
		}
		
		if (amendContract != null && amendContract.getContractSignDeadline() != null) {
			amendTxt = sdf.format(amendContract.getContractSignDeadline());
		} else {
			amendTxt = "";
		}
		
		contractSignDueDate.setValue(getAmend(txt, amendTxt));
		
		txt = "";
		amendTxt = "";

		if(contract.getCommissionRate()!=null){
			txt = contract.getCommissionRate();
		}
		
		if (amendContract != null && amendContract.getCommissionRate() != null) {
			amendTxt = amendContract.getCommissionRate();
		} else {
			amendTxt = "";
		}
		
		commissionRateLabel.setValue(getAmend(txt, amendTxt));
		
		txt = "";
		amendTxt = "";

		if(contract.getOblReturnDate()!=null){
			txt = contract.getOblReturnDate();
		}
		
		if (amendContract != null && amendContract.getOblReturnDate() != null) {
			amendTxt = amendContract.getOblReturnDate();
		} else {
			amendTxt = "";
		}
		
		oblReturnDateLabel.setValue(getAmend(txt, amendTxt) + " Days");

		contractType.setContentMode(ContentMode.HTML);
		contractType.setValue(null);
		
		txt = "";
		amendTxt = "";
		if (contract.getContractTypeId() != null) {

			txt = contract.getContractTypeId().getName();
			if (amendContract != null) {
				amendTxt = amendContract.getContractTypeId().getName();
				contractType.setValue(this.getAmend(txt, amendTxt));
			} else {
				contractType.setValue(txt);
			}

			if (txt.startsWith("LTC")) {
				LongTermContract.setValue("Long Term Contract:");
				if (contract.getLongTermContract() != null)
					longTermContract.setValue(contract.getLongTermContract().getCounterpartyRef());
			}else if(txt.startsWith("LC Agency")) {
				LongTermContract.setValue("LC Agent:");
				if (contract.getLcAgent() != null)
					longTermContract.setValue(contract.getLcAgent().getCompanyName());
			}
		}
		// contractType.setValue(contract.getContractTypeId().getName());

		ciqDueDateLabel.setContentMode(ContentMode.HTML);
		ciqDueDateLabel.setValue(null);

		if (contract.getCiqDueDate() != null) {
			txt = contract.getCiqDueDate().toString();
			// ciqDueDateLabel.setValue(contract.getCiqDueDate().toString());
		} else {
			txt = "";
		}

		if (amendContract != null && amendContract.getCiqDueDate() != null) {
			amendTxt = amendContract.getCiqDueDate().toString();
		} else {
			amendTxt = "";
		}
		ciqDueDateLabel.setValue(this.getAmend(txt, amendTxt) + " Days");

		txt = "";
		amendTxt = "";
		trader.setValue(null);
		trader.setContentMode(ContentMode.HTML);
		if (contract.getTraderId() != null) {
			txt = contract.getTraderId().getUserid();
			if (amendContract != null) {
				amendTxt = amendContract.getTraderId().getUserid();
				trader.setValue(this.getAmend(txt, amendTxt));
			} else {
				trader.setValue(txt);
			}

			// trader.setValue(contract.getTraderId().getUserid());
		}

		profitCenterLabel.setValue(null);
		profitCenterLabel.setContentMode(ContentMode.HTML);

		if (contract.getProfitCenter() != null) {
			profitCenterLabel.setValue(contract.getProfitCenter().getName());
		}

		txt = "";
		amendTxt = "";
		costCenter.setValue(null);
		costCenter.setContentMode(ContentMode.HTML);

		if (contract.getCostCenter() != null) {
			txt = contract.getCostCenter().getName();
			if (amendContract != null) {
				amendTxt = amendContract.getCostCenter().getName();
				costCenter.setValue(this.getAmend(txt, amendTxt));
			} else {
				costCenter.setValue(txt);
			}
			// costCenter.setValue(contract.getCostCenter().getName());
		}

		txt = "";
		amendTxt = "";
		operationUser.setCaption(null);
		if (contract.getOperationUserId() != null) {
			txt = contract.getOperationUserId().getUserid();
			operationUser.setCaption(txt);
		}
		
		operationUser.addClickListener(e->{
			ChangeOperationUser window = context.getBean(ChangeOperationUser.class);
			window.initData(contract);
			window.setWidth("800px");
			UI.getCurrent().addWindow(window);
			
			window.addCloseListener(e2->{
				operationUser.setCaption(contract.getOperationUserId().getUserid());
			});
		});

		// 初始化显示
		paymentDueDate.setValue(null);
		paymentDueDate.setContentMode(ContentMode.HTML);
		txt = "";
		amendTxt = "";
		if (contract.getPaymentDueDate() != null) {
			String name = contract.getPaymentDueDate();
			String preName = name.substring(0, 2);
			String lastName = name.substring(2, name.length());
			;
			if (preName.equals("LD")) {
				txt = lastName + " days after B/L Issue Date";
			} else if (preName.equals("CD")) {
				txt = lastName + " days after Contract Date";
			} else if (preName.equals("CS")) {
				txt = lastName + " days after Contract Sign Date";
			}else if (preName.equals("DD")) {
				txt = "Determine the date " + lastName;
			} else if (preName.equals("BD")) {
				txt = lastName + " days before Laycan Start";
			} else if (preName.equals("SD")) {
				txt = lastName + " days after Vessel Pass SG";
			} else if (preName.equals("DC")) {
				txt = lastName + " days after Custom Declaration";
			} else if (preName.equals("LA")) {
				txt = lastName + " after receiving written notice about actual laycan";
			} else if (preName.equals("LP")) {
				txt = lastName + " after load port documents";
			}else if (preName.equals("VN")) {
				txt = lastName + " after Vessel Nomination";
			}
		}
		if (amendContract != null) {
			if (amendContract.getPaymentDueDate() != null) {
				String name = amendContract.getPaymentDueDate();
				String preName = name.substring(0, 2);
				String lastName = name.substring(2, name.length());
				;
				if (preName.equals("LD")) {
					amendTxt = lastName + " days after B/L Issue Date";
				} else if (preName.equals("CD")) {
					amendTxt = lastName + " days after Contract Date";
				} else if (preName.equals("CS")) {
					amendTxt = lastName + " days after Contract Sign Date";
				} else if (preName.equals("DD")) {
					amendTxt = "Determine the date " + lastName;
				} else if (preName.equals("BD")) {
					amendTxt = lastName + " days before Laycan Start";
				} else if (preName.equals("SD")) {
					amendTxt = lastName + " days after Vessel Pass SG";
				} else if (preName.equals("DC")) {
					amendTxt = lastName + " days after Custom Declaration";
				}else if (preName.equals("LA")) {
					amendTxt = lastName + " after receiving written notice about actual laycan";
				}else if (preName.equals("LP")) {
					amendTxt = lastName + " after load port documents";
				}else if (preName.equals("VN")) {
					amendTxt = lastName + " after Vessel Nomination";
				}
			} else {
				amendTxt = " ";
			}
		} else {
			amendTxt = "";
		}
		paymentDueDate.setValue(this.getAmend(txt, amendTxt));

		txt = "";
		amendTxt = "";
		paymentTerm.setValue(null);
		paymentTerm.setContentMode(ContentMode.HTML);
		if (contract.getPaymentTermId() != null) {

			txt = contract.getPaymentTermId().getName();
			if (amendContract != null) {
				amendTxt = amendContract.getPaymentTermId().getName();
				paymentTerm.setValue(this.getAmend(txt, amendTxt));
			} else {
				paymentTerm.setValue(txt);
			}

		}
		// --updateBy---
		txt = "";
		amendTxt = "";
		updateBy.setValue(null);
		updateBy.setContentMode(ContentMode.HTML);

		if (contract.getUpdateBy() != null) {
			txt = contract.getUpdateBy().getLastname() + contract.getUpdateBy().getFirstname();
			updateBy.setValue(txt);
		}
		// ------
		// 根据paymentterm的值来定义label的值sj
		if (paymentTerm.getValue() != null && !paymentTerm.getValue().equals("")) {
			if (paymentTerm.getValue().equals("L/C")) {
				PaymentDueDate.setValue(StringConstants.LATEST_LC_ISSUE_DATE + ":");
			} else {
				PaymentDueDate.setValue(StringConstants.LATEST_PAYMENT_DUE_DATE + ":");
			}
		} else {
			PaymentDueDate.setValue(StringConstants.LATEST_LC_ISSUE_DATE + ":");
		}

		txt = "";
		amendTxt = "";
		signedDateLabel.setValue(null);
		signedDateLabel.setContentMode(ContentMode.HTML);
		if (contract.getSignedDate() != null) {
			txt = sdf.format(contract.getSignedDate());
		} else {
			txt = "";
		}

		if (amendContract != null && amendContract.getSignedDate() != null) {
			amendTxt = sdf.format(amendContract.getSignedDate());
		} else {
			amendTxt = "";
		}
		signedDateLabel.setValue(this.getAmend(txt, amendTxt));

		txt = "";
		amendTxt = "";
		paymentTermsRemarksLabel.setValue(null);
		paymentTermsRemarksLabel.setContentMode(ContentMode.HTML);
		if (contract.getPaymentTermsRemarks() != null) {
			txt = contract.getPaymentTermsRemarks();
		}
		if (amendContract != null && amendContract.getPaymentTermsRemarks() != null) {
			amendTxt = amendContract.getPaymentTermsRemarks();
		}
		paymentTermsRemarksLabel.setValue(this.getAmend(txt, amendTxt));

		additionalRemarksLabel.setValue(null);
		additionalRemarksLabel.setContentMode(ContentMode.HTML);
		if (contract.getAdditionalRemarks() != null) {
			txt = contract.getAdditionalRemarks();
		} else {
			txt = "";
		}

		if (amendContract != null && amendContract.getAdditionalRemarks() != null) {
			amendTxt = amendContract.getAdditionalRemarks();
		} else {
			amendTxt = "";
		}

		additionalRemarksLabel.setValue(this.getAmend(txt, amendTxt));
		
		//
		signerLabel.setValue(null);
		signerLabel.setContentMode(ContentMode.HTML);
		if (contract.getSigner() != null) {
			txt = contract.getSigner();
		} else {
			txt = "";
		}

		if (amendContract != null && amendContract.getSigner() != null) {
			amendTxt = amendContract.getSigner();
		} else {
			amendTxt = "";
		}
		signerLabel.setValue(this.getAmend(txt, amendTxt));
				
		
		//
		contractLanguageLabel.setValue(null);
		contractLanguageLabel.setContentMode(ContentMode.HTML);
		if (contract.getContractLanguage()!= null) {
			txt = contract.getContractLanguage();
		} else {
			txt = "";
		}

		if (amendContract != null && amendContract.getContractLanguage() != null) {
			amendTxt = amendContract.getContractLanguage();
		} else {
			amendTxt = "";
		}
		contractLanguageLabel.setValue(this.getAmend(txt, amendTxt));
		
		//
		applicableLawLabel.setValue(null);
		applicableLawLabel.setContentMode(ContentMode.HTML);
		if (contract.getApplicableLaw()!= null) {
			txt = contract.getApplicableLaw();
		} else {
			txt = "";
		}

		if (amendContract != null && amendContract.getApplicableLaw() != null) {
			amendTxt = amendContract.getApplicableLaw();
		} else {
			amendTxt = "";
		}
		applicableLawLabel.setValue(this.getAmend(txt, amendTxt));
		
		//
		arbitrationPlaceLabel.setValue(null);
		arbitrationPlaceLabel.setContentMode(ContentMode.HTML);
		if (contract.getArbitrationPlace()!= null) {
			txt = contract.getArbitrationPlace();
		} else {
			txt = "";
		}

		if (amendContract != null && amendContract.getArbitrationPlace() != null) {
			amendTxt = amendContract.getArbitrationPlace();
		} else {
			amendTxt = "";
		}
		arbitrationPlaceLabel.setValue(this.getAmend(txt, amendTxt));
		
		boolean isVisible = false;
		if(contract.getProfitCenter()!=null) {
			isVisible = contract.getProfitCenter().getCostCenterCode().equals("1010406");
		}
		
		signerLabel.setVisible(isVisible);
		SignerLabel.setVisible(isVisible);
		contractLanguageLabel.setVisible(isVisible);
		ContractLanguageLabel.setVisible(isVisible);
		applicableLawLabel.setVisible(isVisible);
		ApplicableLawLabel.setVisible(isVisible);
		arbitrationPlaceLabel.setVisible(isVisible);
		ArbitrationPlaceLabel.setVisible(isVisible);

		// 根据合同的状态控制可操作的功能
		if (contract.getStatusId().getId() == ItemConstants.CONTRACT_STATUS_ContractDraft
				|| contract.getStatusId().getId() == ItemConstants.CONTRACT_STATUS_ContractRejected) {
			Edit.setVisible(true);
			amend.setVisible(false);
			amendCancel.setVisible(false);
			amendPost.setVisible(false);
			ConSubmit.setVisible(true);
			commAdd.setVisible(true);
			upload.setEnabled(true);
			ConCancel.setVisible(true);
			StatusSigned.setVisible(false);
			StatusFulfilled.setVisible(false);
			StatusClosed.setVisible(false);
			cancelPost.setVisible(false);
			terminated.setVisible(false);
			hedged.setVisible(false);
			reOpen.setVisible(false);
		} else if (contract.getStatusId().getId() == ItemConstants.CONTRACT_STATUS_ContractConfirmed) {
			Edit.setVisible(true);
			amend.setVisible(true);
			amendCancel.setVisible(false);
			amendPost.setVisible(false);
			upload.setEnabled(true);
			StatusSigned.setVisible(true);
			StatusFulfilled.setVisible(false);
			StatusClosed.setVisible(false);
			ConCancel.setVisible(false);
			ConSubmit.setVisible(false);
			commAdd.setVisible(false);
			cancelPost.setVisible(false);
			terminated.setVisible(true);
			hedged.setVisible(true);
			reOpen.setVisible(false);
		} else if (contract.getStatusId().getId() == ItemConstants.CONTRACT_STATUS_ContractSigned) {
			Edit.setVisible(false);
			amend.setVisible(true);
			amendCancel.setVisible(false);
			amendPost.setVisible(false);
			upload.setEnabled(true);
			StatusSigned.setVisible(false);
			ConCancel.setVisible(false);
			ConSubmit.setVisible(false);
			commAdd.setVisible(false);
			StatusFulfilled.setVisible(true);
			terminated.setVisible(true);
			hedged.setVisible(true);
			cancelPost.setVisible(false);
			reOpen.setVisible(false);
		} else if (contract.getStatusId().getId() == ItemConstants.CONTRACT_STATUS_ContractAmend
				|| contract.getStatusId().getId() == ItemConstants.CONTRACT_STATUS_ContractAmendReject) {
			StatusClosed.setVisible(false);
			amend.setVisible(false);
			amendPost.setVisible(true);
			amendCancel.setVisible(true);
			Edit.setVisible(true);
			upload.setEnabled(true);
			commAdd.setVisible(true);
			StatusFulfilled.setVisible(false);
			StatusSigned.setVisible(false);
			ConCancel.setVisible(false);
			ConSubmit.setVisible(false);
			cancelPost.setVisible(false);
			terminated.setVisible(false);
			hedged.setVisible(false);
			reOpen.setVisible(false);
		} else if (contract.getStatusId().getId() == ItemConstants.CONTRACT_STATUS_ContractFulfill) {
			Edit.setVisible(false);
			upload.setEnabled(true);
			StatusSigned.setVisible(false);
			ConCancel.setVisible(false);
			amendCancel.setVisible(false);
			ConSubmit.setVisible(false);
			commAdd.setVisible(false);
			StatusFulfilled.setVisible(false);
			StatusClosed.setVisible(true);
			amend.setVisible(true);
			amendPost.setVisible(false);
			cancelPost.setVisible(false);
			terminated.setVisible(true);
			hedged.setVisible(true);
			reOpen.setVisible(false);
		} else if (contract.getStatusId().getId() == ItemConstants.CONTRACT_STATUS_ContractPosted
				|| contract.getStatusId().getId() == ItemConstants.CONTRACT_STATUS_ContractAmendPost) {
			cancelPost.setVisible(false);
			Edit.setVisible(false);
			amend.setVisible(false);
			amendPost.setVisible(false);
			ConSubmit.setVisible(false);
			commAdd.setVisible(false);
			upload.setEnabled(true);
			ConCancel.setVisible(false);
			StatusSigned.setVisible(false);
			amendCancel.setVisible(false);
			StatusFulfilled.setVisible(false);
			StatusClosed.setVisible(false);
			terminated.setVisible(false);
			hedged.setVisible(false);
			reOpen.setVisible(false);
		}else if(contract.getStatusId().getId() == ItemConstants.CONTRACT_STATUS_ContractClose) {
			reOpen.setVisible(true);
			cancelPost.setVisible(false);
			Edit.setVisible(false);
			amend.setVisible(false);
			amendPost.setVisible(false);
			ConSubmit.setVisible(false);
			commAdd.setVisible(false);
			upload.setEnabled(false);
			ConCancel.setVisible(false);
			StatusSigned.setVisible(false);
			amendCancel.setVisible(false);
			StatusFulfilled.setVisible(false);
			StatusClosed.setVisible(false);
			terminated.setVisible(false);
			hedged.setVisible(false);
		}else {
			cancelPost.setVisible(false);
			Edit.setVisible(false);
			amend.setVisible(false);
			amendPost.setVisible(false);
			ConSubmit.setVisible(false);
			commAdd.setVisible(false);
			upload.setEnabled(false);
			ConCancel.setVisible(false);
			StatusSigned.setVisible(false);
			amendCancel.setVisible(false);
			StatusFulfilled.setVisible(false);
			StatusClosed.setVisible(false);
			terminated.setVisible(false);
			hedged.setVisible(false);
			reOpen.setVisible(false);
		}

		// 如果合同是面向psu的出口合同，才显示同步到psu的按钮
		if (contract.getRoleId().equals(ItemEnum.getInstance().CONTRACT_ROLE_SELLER.getItem())
				&& contract.getCounterpartyId()!=null && contract.getCounterpartyId().getCompanyCode()!=null &&  contract.getCounterpartyId().getCompanyCode().equals("PSU")
				&& (contract.getStatusId().getId() == ItemConstants.CONTRACT_STATUS_ContractConfirmed
						|| contract.getStatusId().getId() == ItemConstants.CONTRACT_STATUS_ContractSigned
						|| contract.getStatusId().getId() == ItemConstants.CONTRACT_STATUS_ContractFulfill)) {
			sendToPSUBtn.setVisible(true);
		} else {
			sendToPSUBtn.setVisible(false);
		}
		Item contractEvent = new Item();
		contractEvent.setId(ItemConstants.ITEM_CONTRACT);

		ContractShipmentEvent contractShipmentEvent = contractShipmentEventService.findByContractAndEventId(contract,
				contractEvent);

		contractEventFileList.clear();

		if (contractShipmentEvent != null && contractShipmentEvent.getContractEventFileList() != null) {
			for (ContractEventFile contractEventFile : contractShipmentEvent.getContractEventFileList()) {
				contractEventFileList.add(contractEventFile);
			}
			contractEventFileContainer.removeAllItems();
			contractEventFileContainer.addAll(contractEventFileList);
		} else {
			contractEventFileContainer.removeAllItems();
		}

		table.setPageLength(table.getItemIds().size());

		// 资源
		buildResourceInfo();
	}

	private void buildResourceInfo() {
		resourceTabSheet.removeAllComponents();

		// 初始化子项资源
		List<Contractresource> resources = contractresourceService.findByContract(contract);
		int i = 0;
		for (Contractresource resource : resources) {
			resourceTabSheet.addTab(buildResourceTab(resource, i)).setCaption(getResourceCaption(resource));
			i++;
		}

	}

	private VerticalLayout buildResourceTab(Contractresource resourceItem, int i) {
		VerticalLayout resourceLayout = new VerticalLayout();
		resourceLayout.setSpacing(true);
		List<ContractResourcePriceAmend> amendProvisionalPriceList = null;
		List<ContractResourcePriceAmend> amendFinalPriceList = null;
		List<ContractResourcePriceAmend> amendFreightPriceList = null;
		List<ContractResourcePriceAmend> amendCommissionPriceList = null;

		ContractresourceAmend amendResource = null;

		if (contract.getStatusId().getId() == ItemConstants.CONTRACT_STATUS_ContractAmend
				|| contract.getStatusId().getId() == ItemConstants.CONTRACT_STATUS_ContractAmendPost
				|| contract.getStatusId().getId() == ItemConstants.CONTRACT_STATUS_ContractAmendReject) {
			if (amendContract != null)
				amendResource = contractresourceAmendService.findByContractAmendAndResourceRef(amendContract,
						resourceItem.getResourceRef());
		}

		if (amendResource != null) {
			amendProvisionalPriceList = contractResourcePriceAmendService.findByResourceIdType(amendResource.getId(),
					ItemConstants.ITEM_PROVISIONAL_PRICE);
			amendFinalPriceList = contractResourcePriceAmendService.findByResourceIdType(amendResource.getId(),
					ItemConstants.ITEM_FINAL_PRICE);
			amendFreightPriceList = contractResourcePriceAmendService.findByResourceIdType(amendResource.getId(),
					ItemEnum.getInstance().FREIGHT_PRICE.getId());
			amendCommissionPriceList = contractResourcePriceAmendService.findByResourceIdType(amendResource.getId(),
					ItemEnum.getInstance().COMMISION_PRICE.getId());
		}

		SimpleDateFormat sdfhms = new SimpleDateFormat("yyyy-MM-dd");
		// 自定义容器
		ERPPanel commodityInfoPanel = new ERPPanel();
		// commodityInfoPanel.addStyleName("erp-mr-10");
		commodityInfoPanel.setCaption(StringConstants.COMMODITY_DESCRIPTION);

		String resourceRefTxt = "";

		if (contract.getRoleId() != null && contract.getRoleId().getId() != null
				&& contract.getRoleId().getId().intValue() == ItemConstants.ITEM_ROLE_SELLER) {
			StringBuffer sb = new StringBuffer();
			sb.append("Batch").append(i).append(":").append(resourceItem.getResourceRef()).append(" ResourceID:")
					.append(resourceItem.getCounterpartyResource() == null ? ""
							: resourceItem.getCounterpartyResource().getResourceRef());
			resourceRefTxt = sb.toString();
		} else {
			resourceRefTxt = "Resource" + i + ": " + resourceItem.getResourceRef();
		}

		commodityInfoPanel.setHeader(resourceRefTxt);

		resourceLayout.addComponent(commodityInfoPanel);

		// gridview
		GridLayout commodityInfo = new GridLayout(4, 21);
		commodityInfo.addStyleName("erp-form-view");
		commodityInfo.setWidth("100%");
		// commodityInfo.setSpacing(true);
		commodityInfoPanel.addBodyContent(commodityInfo);

		// ************* Line 1 *****************
		Label Commodity = new Label(StringConstants.COMMODITY + ":");
		Commodity.addStyleName("erp-control-label");
		Label CommodityValue = new Label();
		CommodityValue.setContentMode(ContentMode.HTML);
		String commodityTxt = "";
		Commodity commodity = commodityService.findById(resourceItem.getCommodityId());
		Commodity commodityAmend = amendResource!=null?commodityService.findById(amendResource.getCommodityId()):null;
		if (commodity != null && commodity.getGroup() != null) {
			commodityTxt = commodity.getGroup().getName();
			// CommodityValue.setValue(resourceItem.getCommodity().getGroup().getName());
		}

		if (amendResource != null && commodityAmend != null
				&& commodityAmend.getGroup() != null && !commodityTxt.equals("")) {
			commodityTxt = this.getAmend(commodityTxt, commodityAmend.getGroup().getName());
		}

		CommodityValue.setValue(commodityTxt);

		CommodityValue.addStyleName("erp-form-control");

		Label Brand = new Label(StringConstants.Brand + ":");
		Brand.addStyleName("erp-control-label");
		Label BrandValue = new Label();
		BrandValue.setContentMode(ContentMode.HTML);

		String txt = "";
		String amendTxt = "";
		if (commodity != null) {
			txt = commodity.getName();
			amendTxt = "";
			if (amendResource != null && commodityAmend != null) {
				amendTxt = commodityAmend.getName();
			}
			BrandValue.setValue(this.getAmend(txt, amendTxt));
		}
		BrandValue.addStyleName("erp-form-control");

		// ************* Line 2 *****************
		Label commodityNameCn = new Label(StringConstants.Commodity_CN + ":");
		commodityNameCn.addStyleName("erp-control-label");
		Label commodityNameCnValue = new Label(
				commodity == null ? "" : commodity.getCnName());
		commodityNameCnValue.addStyleName("erp-form-control");

		Label Quantity = new Label(StringConstants.QUANTITY + ":");
		Quantity.addStyleName("erp-control-label");
		Label QuantityValue = new Label(FormatUtil.formatBigDecimal(resourceItem.getQuantity()));
		QuantityValue.addStyleName("erp-form-control");

		String quantityTxt = resourceItem.getQuantity().toPlainString();
		QuantityValue.setContentMode(ContentMode.HTML);

		QuantityValue.setValue(quantityTxt);

		if (amendResource != null && amendResource.getQuantity() != null
				&& !amendResource.getQuantity().equals(resourceItem.getQuantity())) {
			QuantityValue.setValue(this.getAmend(quantityTxt, amendResource.getQuantity().toPlainString()));
		}

		Label Tolerance = new Label();
		Tolerance.setContentMode(ContentMode.HTML);

		txt = "+" + FormatUtil.formatBigDecimal(resourceItem.getTolerancePlus()) + "%/-"
				+ FormatUtil.formatBigDecimal(resourceItem.getToleranceMinus()) + "%";
		amendTxt = "";
		if (amendResource != null) {
			amendTxt = "+" + FormatUtil.formatBigDecimal(amendResource.getTolerancePlus()) + "%/-"
					+ FormatUtil.formatBigDecimal(amendResource.getToleranceMinus()) + "%";
		}
		Tolerance.setValue(this.getAmend(txt, amendTxt));

		Tolerance.addStyleName("erp-form-control");

		// ************* Line 3 *****************
		Label unitform = new Label(StringConstants.Unit + ":");
		unitform.addStyleName("erp-control-label");
		Label unit = new Label();
		unit.setContentMode(ContentMode.HTML);
		txt = resourceItem.getUint() == null ? "" : resourceItem.getUint().getName();
		amendTxt = "";

		if (amendResource != null) {
			amendTxt = amendResource.getUint() == null ? " " : amendResource.getUint().getName();
		}
		unit.setValue(this.getAmend(txt, amendTxt));

		unit.addStyleName("erp-form-control");

		Label currency = new Label(StringConstants.Currency + ":");
		currency.addStyleName("erp-control-label");
		Label cuurencyValue = new Label();
		cuurencyValue.setContentMode(ContentMode.HTML);

		txt = resourceItem.getCurrency() == null ? "" : resourceItem.getCurrency().getName();
		amendTxt = "";
		if (amendResource != null) {
			amendTxt = amendResource.getCurrency() == null ? " " : amendResource.getCurrency().getName();
		}
		cuurencyValue.setValue(this.getAmend(txt, amendTxt));

		cuurencyValue.addStyleName("erp-form-control");

		// ************* Line 4 *****************

		Label priceshortform = new Label(StringConstants.Price_Short_Form + ":");
		priceshortform.addStyleName("erp-control-label");
		Label priceshortformValue = new Label();
		priceshortformValue.setContentMode(ContentMode.HTML);
		txt = resourceItem.getPriceDetail();
		amendTxt = "";
		if (amendResource != null) {
			amendTxt = amendResource.getPriceDetail();
		}
		priceshortformValue.setValue(this.getAmend(txt, amendTxt));

		priceshortformValue.addStyleName("erp-form-control");

		// ************* Line 5 *****************
		Label priceformula = new Label(StringConstants.Price_Details + ":");
		priceformula.addStyleName("erp-control-label");
		Label priceformulaValue = new Label();
		amendTxt = "";
		txt = resourceItem.getPriceFormula();
		if (amendResource != null) {
			amendTxt = amendResource.getPriceFormula();
		}
		priceformulaValue.setContentMode(ContentMode.HTML);
		priceformulaValue.setValue(this.getAmend(txt, amendTxt));

		priceformulaValue.addStyleName("erp-form-control");

		// ************* Line 6 *****************
		// Laycan Start Date
		Label laycanStartDateLabel = new Label(StringConstants.Laycan_Start_Date + ":");
		laycanStartDateLabel.addStyleName("erp-control-label");

		Label laycanStartDateValue = new Label();
		laycanStartDateValue.setContentMode(ContentMode.HTML);
		txt = "";
		amendTxt = "";
		if (resourceItem.getLaycanStartDate() != null) {
			txt = sdfhms.format(resourceItem.getLaycanStartDate());
		}
		if (amendResource != null) {
			if (amendResource.getLaycanStartDate() != null) {
				amendTxt = sdfhms.format(amendResource.getLaycanStartDate());
			} else {
				amendTxt = " ";
			}
		}
		laycanStartDateValue.setValue(this.getAmend(txt, amendTxt));

		laycanStartDateValue.addStyleName("erp-form-control");

		// Laycan End Date
		Label laycanEndDateLabel = new Label(StringConstants.Laycan_End_Date + ":");
		laycanEndDateLabel.addStyleName("erp-control-label");
		Label laycanEndDateValue = new Label();
		laycanEndDateValue.setContentMode(ContentMode.HTML);
		txt = "";
		amendTxt = "";
		if (resourceItem.getLaycanEndDate() != null) {
			txt = sdfhms.format(resourceItem.getLaycanEndDate());
		}
		if (amendResource != null) {
			if (amendResource.getLaycanEndDate() != null) {
				amendTxt = sdfhms.format(amendResource.getLaycanEndDate());
			} else {
				amendTxt = " ";
			}
		}
		laycanEndDateValue.setValue(this.getAmend(txt, amendTxt));

		laycanEndDateValue.addStyleName("erp-form-control");

		// ************* Line 7 *****************
		// Load Port
		Label loadPortLabel = new Label(StringConstants.Load_Port + ":");
		loadPortLabel.addStyleName("erp-control-label");
		Label loadPortValue = new Label();

		loadPortValue.setContentMode(ContentMode.HTML);

		txt = resourceItem.getLoadPort() == null ? "" : resourceItem.getLoadPort().getName();
		amendTxt = "";
		if (amendResource != null) {
			amendTxt = resourceItem.getLoadPort() == null ? " " : resourceItem.getLoadPort().getName();
		}

		loadPortValue.setValue(this.getAmend(txt, amendTxt));

		loadPortValue.addStyleName("erp-form-control");

		// Discharging Port
		Label dischargingPortLabel = new Label(StringConstants.Discharging_Port + ":");
		dischargingPortLabel.addStyleName("erp-control-label");
		Label dischargingPortValue = new Label();
		dischargingPortValue.setContentMode(ContentMode.HTML);

		txt = resourceItem.getDischargingPort() == null ? "" : resourceItem.getDischargingPort().getName();
		amendTxt = "";

		if (amendResource != null) {
			amendTxt = amendResource.getDischargingPort() == null ? " " : amendResource.getDischargingPort().getName();
		}
		dischargingPortValue.setValue(this.getAmend(txt, amendTxt));

		dischargingPortValue.addStyleName("erp-form-control");

		// ************* Line 8 *****************
		// Incoterms
		Label incotermsLabel = new Label(StringConstants.Incoterms + ":");
		incotermsLabel.addStyleName("erp-control-label");
		Label incotermsValue = new Label();
		incotermsValue.setContentMode(ContentMode.HTML);
		txt = resourceItem.getIncoterms() == null ? "" : resourceItem.getIncoterms().getName();
		amendTxt = "";

		if (amendResource != null) {
			amendTxt = amendResource.getIncoterms() == null ? " " : amendResource.getIncoterms().getName();
		}
		incotermsValue.setValue(this.getAmend(txt, amendTxt));

		incotermsValue.addStyleName("erp-form-control");
		incotermsValue.setWidth("100%");

		// Basis Port
		Label basisPortLabel = new Label(StringConstants.BASIS_PORT + ":");
		basisPortLabel.addStyleName("erp-control-label");
		Label basisPortValue = new Label();
		basisPortValue.setContentMode(ContentMode.HTML);
		txt = resourceItem.getBasisPort() == null ? "" : resourceItem.getBasisPort().getName();
		amendTxt = "";

		if (amendResource != null) {
			amendTxt = amendResource.getBasisPort() == null ? " " : amendResource.getBasisPort().getName();
		}
		basisPortValue.setValue(this.getAmend(txt, amendTxt));

		basisPortValue.addStyleName("erp-form-control");
		basisPortValue.setWidth("100%");

		// Settlement
		Label settlementLabel = new Label(StringConstants.Weight_Settlement + ":");
		settlementLabel.addStyleName("erp-control-label");
		Label settlementValue = new Label();
		settlementValue.setContentMode(ContentMode.HTML);

		txt = resourceItem.getSettlement() == null ? "" : resourceItem.getSettlement().getName();
		amendTxt = "";

		if (amendResource != null) {
			amendTxt = amendResource.getSettlement() == null ? " " : amendResource.getSettlement().getName();
		}
		settlementValue.setValue(this.getAmend(txt, amendTxt));

		settlementValue.addStyleName("erp-form-control");
		settlementValue.setWidth("100%");

		Label priceUintLabel = new Label(StringConstants.Unit_Settlement + ":");
		priceUintLabel.addStyleName("erp-control-label");
		Label priceUintValue = new Label();
		priceUintValue.setContentMode(ContentMode.HTML);
		txt = resourceItem.getPriceUint() == null ? "" : resourceItem.getPriceUint().getName();
		amendTxt = "";

		if (amendResource != null) {
			amendTxt = amendResource.getPriceUint() == null ? " " : amendResource.getPriceUint().getName();
		}
		priceUintValue.setValue(this.getAmend(txt, amendTxt));

		priceUintValue.addStyleName("erp-form-control");
		priceUintValue.setWidth("100%");

		Label feSettlementLabel = new Label(StringConstants.Fe_Settlement + ":");
		feSettlementLabel.addStyleName("erp-control-label");
		Label feSettlementValue = new Label();
		feSettlementValue.setContentMode(ContentMode.HTML);
		txt = resourceItem.getFeSettlement() == null ? "" : resourceItem.getFeSettlement().getName();
		amendTxt = "";
		if (amendResource != null) {
			amendTxt = amendResource.getFeSettlement() == null ? " " : amendResource.getFeSettlement().getName();
		}
		feSettlementValue.setValue(this.getAmend(txt, amendTxt));

		feSettlementValue.addStyleName("erp-form-control");
		feSettlementValue.setWidth("100%");

		Label chemicalSettlementLabel = new Label(StringConstants.Chemical_Settlement + ":");
		chemicalSettlementLabel.addStyleName("erp-control-label");
		Label chemicalSettlementValue = new Label();
		chemicalSettlementValue.setContentMode(ContentMode.HTML);
		txt = resourceItem.getChemicalSettlement() == null ? "" : resourceItem.getChemicalSettlement().getName();
		amendTxt = "";
		if (amendResource != null) {
			amendTxt = amendResource.getChemicalSettlement() == null ? " "
					: amendResource.getChemicalSettlement().getName();
		}

		chemicalSettlementValue.setValue(this.getAmend(txt, amendTxt));

		chemicalSettlementValue.addStyleName("erp-form-control");
		chemicalSettlementValue.setWidth("100%");

		// ************* Line 10 *****************
		// Floor Price Applicable:
		Label isFloorPriceLabel = new Label(StringConstants.Floor_Price_Applicable + ":");
		isFloorPriceLabel.addStyleName("erp-control-label");
		CheckBox isFloorPriceValue = new CheckBox();
		isFloorPriceValue.setEnabled(false);
		isFloorPriceValue.addStyleName("erp-checkbox");
		isFloorPriceValue.setWidth("100%");
		isFloorPriceValue.setValue(resourceItem.getIsFloorPrice() == null ? false : resourceItem.getIsFloorPrice());

		// ************* Line 11 *****************
		// Floor Price Details
		Label floorPriceDetailsLabel = new Label(StringConstants.Floor_Price_Details + ":");
		floorPriceDetailsLabel.addStyleName("erp-control-label");
		Label floorPriceDetailsValue = new Label();
		floorPriceDetailsValue.setContentMode(ContentMode.HTML);
		txt = resourceItem.getFloorPriceDetails() == null ? "" : resourceItem.getFloorPriceDetails();
		amendTxt = "";
		if (amendResource != null) {
			amendTxt = amendResource.getFloorPriceDetails() == null ? " " : amendResource.getFloorPriceDetails();
		}
		floorPriceDetailsValue.setValue(this.getAmend(txt, amendTxt));
		floorPriceDetailsValue.addStyleName("erp-form-control");
		floorPriceDetailsValue.setWidth("100%");

		// ************* Line 12 *****************
		// Notes
		Label memoLabel = new Label(StringConstants.Notes + ":");
		memoLabel.addStyleName("erp-control-label");
		Label memoValue = new Label();
		memoValue.setContentMode(ContentMode.HTML);
		txt = resourceItem.getMemo() == null ? "" : resourceItem.getMemo();
		amendTxt = "";

		if (amendResource != null) {
			amendTxt = amendResource.getMemo() == null ? " " : amendResource.getMemo();
		}
		memoValue.setValue(this.getAmend(txt, amendTxt));

		memoValue.addStyleName("erp-form-control");
		memoValue.setWidth("100%");

		// rmb sales
		Label rmbSalesLabel = new Label(StringConstants.COMMENTS + ":");
		rmbSalesLabel.addStyleName("erp-control-label");
		Label rmbSalesValue = new Label();
		rmbSalesValue.setContentMode(ContentMode.HTML);
		txt = resourceItem.getRmbSales() == null ? "" : resourceItem.getRmbSales();
		amendTxt = "";

		if (amendResource != null) {
			amendTxt = amendResource.getRmbSales() == null ? " " : amendResource.getRmbSales();
		}
		rmbSalesValue.setValue(this.getAmend(txt, amendTxt));
		rmbSalesValue.addStyleName("erp-form-control");
		rmbSalesValue.setWidth("100%");

		// Turntime
		Label turntimeLabel = new Label(StringConstants.Turntime + ":");
		turntimeLabel.addStyleName("erp-control-label");
		Label turntimeValue = new Label();
		turntimeValue.setContentMode(ContentMode.HTML);
		txt = resourceItem.getTurntime() == null ? "" : resourceItem.getTurntime();
		amendTxt = "";

		if (amendResource != null) {
			amendTxt = amendResource.getTurntime() == null ? " " : amendResource.getTurntime();
		}
		turntimeValue.setValue(this.getAmend(txt, amendTxt));
		turntimeValue.addStyleName("erp-form-control");
		turntimeValue.setWidth("100%");
		// Demurrage Rate
		Label demurrageRateLabel = new Label(StringConstants.Demurrage_Rate + ":");
		demurrageRateLabel.addStyleName("erp-control-label");
		Label demurrageRateValue = new Label();
		demurrageRateValue.setContentMode(ContentMode.HTML);
		txt = resourceItem.getDemurrageRate() == null ? "" : resourceItem.getDemurrageRate().toString();
		amendTxt = "";
		if (amendResource != null) {
			amendTxt = amendResource.getDemurrageRate() == null ? " " : amendResource.getDemurrageRate().toString();
		}
		demurrageRateValue.setValue(this.getAmend(txt, amendTxt));
		demurrageRateValue.addStyleName("erp-form-control");
		demurrageRateValue.setWidth("100%");

		// Latest shipment Date
		Label latestShipmentDateLabel = new Label(StringConstants.Latest_shipment_Date + ":");
		latestShipmentDateLabel.addStyleName("erp-control-label");
		Label latestShipmentDateValue = new Label();
		latestShipmentDateValue.setContentMode(ContentMode.HTML);
		txt = "";
		amendTxt = "";
		if (resourceItem.getLatestShipmentDate() != null) {
			txt = sdfhms.format(resourceItem.getLatestShipmentDate());
		}
		if (amendResource != null) {
			if (amendResource.getLatestShipmentDate() != null) {
				amendTxt = sdfhms.format(amendResource.getLatestShipmentDate());
			} else {
				amendTxt = " ";
			}
		}
		latestShipmentDateValue.setValue(this.getAmend(txt, amendTxt));

		latestShipmentDateValue.addStyleName("erp-form-control");

		// Latest Arrival Date
		Label latestArrivalPeriodDateLabel = new Label(StringConstants.Latest_Arrival_Date + ":");
		latestArrivalPeriodDateLabel.addStyleName("erp-control-label");
		Label latestArrivalPeriodDateValue = new Label();
		latestArrivalPeriodDateValue.setContentMode(ContentMode.HTML);
		txt = "";
		amendTxt = "";
		if (resourceItem.getLatestArrivalPeriodDate() != null) {
			txt = sdfhms.format(resourceItem.getLatestArrivalPeriodDate());
		}
		if (amendResource != null) {
			if (amendResource.getLatestArrivalPeriodDate() != null) {
				amendTxt = sdfhms.format(amendResource.getLatestArrivalPeriodDate());
			} else {
				amendTxt = " ";
			}
		}
		latestArrivalPeriodDateValue.setValue(this.getAmend(txt, amendTxt));

		latestArrivalPeriodDateValue.addStyleName("erp-form-control");

		// latestLcDate
		Label latestLcDateLabel = new Label(StringConstants.LATEST_LC_DATE + ":");
		latestLcDateLabel.addStyleName("erp-control-label");
		Label latestLcDateValue = new Label();
		latestLcDateValue.setContentMode(ContentMode.HTML);
		txt = "";
		amendTxt = "";
		if (resourceItem.getLatestLcDate() != null) {
			txt = sdfhms.format(resourceItem.getLatestLcDate());
		}
		if (amendResource != null) {
			if (amendResource.getLatestLcDate() != null) {
				amendTxt = sdfhms.format(amendResource.getLatestLcDate());
			} else {
				amendTxt = " ";
			}
		}
		latestLcDateValue.setValue(this.getAmend(txt, amendTxt));

		latestLcDateValue.addStyleName("erp-form-control");

		// latestLcDateDesc
		Label latestLcDateDescLabel = new Label(StringConstants.LATEST_LC_DATE_DESC + ":");
		latestLcDateDescLabel.addStyleName("erp-control-label");
		Label latestLcDateDescValue = new Label();
		latestLcDateDescValue.setContentMode(ContentMode.HTML);

		txt = resourceItem.getLatestLcDateDesc() == null ? "" : resourceItem.getLatestLcDateDesc();
		amendTxt = "";
		if (amendResource != null) {
			amendTxt = amendResource.getLatestLcDateDesc() == null ? " " : amendResource.getLatestLcDateDesc();
		}
		latestLcDateDescValue.setValue(this.getAmend(txt, amendTxt));

		latestLcDateDescValue.addStyleName("erp-form-control");

		// latestCiqDate
		Label latestCiqDateLabel = new Label(StringConstants.LATEST_CIQ_DATE + ":");
		latestCiqDateLabel.addStyleName("erp-control-label");
		Label latestCiqDateValue = new Label();
		latestCiqDateValue.setContentMode(ContentMode.HTML);
		txt = "";
		amendTxt = "";
		if (resourceItem.getLatestCiqDate() != null) {
			txt = sdfhms.format(resourceItem.getLatestCiqDate());
		}
		if (amendResource != null) {
			if (amendResource.getLatestCiqDate() != null) {
				amendTxt = sdfhms.format(amendResource.getLatestCiqDate());
			} else {
				amendTxt = " ";
			}
		}
		latestCiqDateValue.setValue(this.getAmend(txt, amendTxt));

		latestCiqDateValue.addStyleName("erp-form-control");

		// latestCiqDateDesc
		Label latestCiqDateDescLabel = new Label(StringConstants.LATEST_CIQ_DATE_DESC + ":");
		latestCiqDateDescLabel.addStyleName("erp-control-label");
		Label latestCiqDateDescValue = new Label();
		latestCiqDateDescValue.setContentMode(ContentMode.HTML);
		txt = resourceItem.getLatestCiqDateDesc() == null ? "" : resourceItem.getLatestCiqDateDesc();
		amendTxt = "";
		if (amendResource != null) {
			amendTxt = amendResource.getLatestLcDateDesc() == null ? " " : amendResource.getLatestLcDateDesc();
		}
		latestCiqDateDescValue.setValue(this.getAmend(txt, amendTxt));

		latestCiqDateDescValue.addStyleName("erp-form-control");

		// preInsurance
		Label preInsuranceLabel = new Label(StringConstants.PRE_INSURANCE);
		preInsuranceLabel.addStyleName("erp-control-label");

		Label preInsuranceGroupValue = new Label();
		preInsuranceGroupValue.addStyleName("erp-form-control");
		if (resourceItem.getPreInsurance() != null && !resourceItem.getPreInsurance().equals("")) {
			if (resourceItem.getPreInsurance().equals("Yes")) {
				preInsuranceGroupValue.setValue("Yes");
			} else if (resourceItem.getPreInsurance().equals("No")) {
				preInsuranceGroupValue.setValue("No");
			}
		}
		
		// Disport Rate
		Label disportRateLabel = new Label(StringConstants.Disport_Rate + ":");
		disportRateLabel.addStyleName("erp-control-label");
		Label disportRateValue = new Label();
		disportRateValue.setContentMode(ContentMode.HTML);
		txt = resourceItem.getDisportRate() == null ? "" : resourceItem.getDisportRate().toString();
		amendTxt = "";
		if (amendResource != null) {
			amendTxt = amendResource.getDisportRate() == null ? " " : amendResource.getDisportRate().toString();
		}
		disportRateValue.setValue(this.getAmend(txt, amendTxt));
		disportRateValue.addStyleName("erp-form-control");
		disportRateValue.setWidth("100%");
		
		// Ni Type 
		Label niTypeLabel = new Label(StringConstants.Ni_Type + ":");
		niTypeLabel.addStyleName("erp-control-label");
		Label niTypeValue = new Label();
		niTypeValue.setContentMode(ContentMode.HTML);
		txt = resourceItem.getNiType() == null ? "" : resourceItem.getNiType().getName();
		amendTxt = "";
		if (amendResource != null) {
			amendTxt = amendResource.getNiType() == null ? " " : amendResource.getNiType().getName();
		}
		niTypeValue.setValue(this.getAmend(txt, amendTxt));
		niTypeValue.addStyleName("erp-form-control");
		niTypeValue.setWidth("100%");
		
		if(commodity.getGroup().getId().intValue()==ItemEnum.getInstance().COMMODITY_GROUP_N.getId()) {
			niTypeLabel.setVisible(true);
			niTypeValue.setVisible(true);
		}else {
			niTypeLabel.setVisible(false);
			niTypeValue.setVisible(false);	
		}

		commodityInfo.addComponent(Commodity, 0, 0);
		commodityInfo.addComponent(CommodityValue, 1, 0);
		commodityInfo.addComponent(Brand, 2, 0);
		commodityInfo.addComponent(BrandValue, 3, 0);
		
		commodityInfo.addComponent(commodityNameCn, 0, 1);
		commodityInfo.addComponent(commodityNameCnValue, 1, 1, 3, 1);
		
		commodityInfo.addComponent(Quantity, 0, 2);
		commodityInfo.addComponent(QuantityValue, 1, 2);
		commodityInfo.addComponent(Tolerance, 2, 2, 3, 2);
		
		commodityInfo.addComponent(unitform, 0, 3);
		commodityInfo.addComponent(unit, 1, 3);
		commodityInfo.addComponent(currency, 2, 3);
		commodityInfo.addComponent(cuurencyValue, 3, 3);
		
		commodityInfo.addComponent(priceshortform, 0, 4);
		commodityInfo.addComponent(priceshortformValue, 1, 4, 3, 4);
		
		Item incoterms = resourceItem.getIncoterms();
		if (NumberUtils.parseInt(incoterms.getId()) == ItemEnum.getInstance().INCORTERM_TYPE_CFR.getId() || NumberUtils.parseInt(incoterms.getId()) == ItemEnum.getInstance().INCORTERM_TYPE_CIF.getId() ) {
			commodityInfo.addComponent(incotermsLabel, 0, 5);
			commodityInfo.addComponent(incotermsValue, 1, 5);
			commodityInfo.addComponent(basisPortLabel, 2, 5);
			commodityInfo.addComponent(basisPortValue, 3, 5);
		} else {
			commodityInfo.addComponent(incotermsLabel, 0, 5);
			commodityInfo.addComponent(incotermsValue, 1, 5, 3, 5);
		}
		
		commodityInfo.addComponent(priceformula, 0, 6);
		commodityInfo.addComponent(priceformulaValue, 1, 6, 3, 6);
		
		commodityInfo.addComponent(laycanStartDateLabel, 0, 7);
		commodityInfo.addComponent(laycanStartDateValue, 1, 7);
		commodityInfo.addComponent(laycanEndDateLabel, 2, 7);
		commodityInfo.addComponent(laycanEndDateValue, 3, 7);
		
		commodityInfo.addComponent(loadPortLabel, 0, 8);
		commodityInfo.addComponent(loadPortValue, 1, 8);
		commodityInfo.addComponent(latestShipmentDateLabel, 2, 8);
		commodityInfo.addComponent(latestShipmentDateValue, 3, 8);
		
		commodityInfo.addComponent(dischargingPortLabel, 0, 9);
		commodityInfo.addComponent(dischargingPortValue, 1, 9);
		commodityInfo.addComponent(latestArrivalPeriodDateLabel, 2, 9);
		commodityInfo.addComponent(latestArrivalPeriodDateValue, 3, 9);

		commodityInfo.addComponent(priceUintLabel, 2, 10);
		commodityInfo.addComponent(priceUintValue, 3, 10);
		commodityInfo.addComponent(feSettlementLabel, 0, 10);
		commodityInfo.addComponent(feSettlementValue, 1, 10);
		
		commodityInfo.addComponent(chemicalSettlementLabel, 0, 11);
		commodityInfo.addComponent(chemicalSettlementValue, 1, 11);
		commodityInfo.addComponent(turntimeLabel, 2, 11);
		commodityInfo.addComponent(turntimeValue, 3, 11);
		
		commodityInfo.addComponent(settlementLabel, 0, 12);
		commodityInfo.addComponent(settlementValue, 1, 12);
		commodityInfo.addComponent(demurrageRateLabel, 2, 12);
		commodityInfo.addComponent(demurrageRateValue, 3, 12);
		
		commodityInfo.addComponent(disportRateLabel, 0, 13);
		commodityInfo.addComponent(disportRateValue, 1, 13);
		
		commodityInfo.addComponent(niTypeLabel, 2, 13);
		commodityInfo.addComponent(niTypeValue, 3, 13);
		
		commodityInfo.addComponent(rmbSalesLabel, 0, 14);
		commodityInfo.addComponent(rmbSalesValue, 1, 14, 3, 14);
		
		commodityInfo.addComponent(memoLabel, 0, 15);
		commodityInfo.addComponent(memoValue, 1, 15, 3, 15);

		if (resourceItem.getContract().getRoleId().getId() == 2) {
			commodityInfo.addComponent(preInsuranceLabel, 0, 16);
			commodityInfo.addComponent(preInsuranceGroupValue, 1, 16, 3, 16);
		}

		Table provisionalPriceTable = new Table();

		provisionalPriceTable.addStyleName("erp-table erp-table-striped");
		provisionalPriceTable.setCaption("Provisional Price");
		provisionalPriceTable.setWidth("90%");
		BeanItemContainer provisionalPriceContainer = new BeanItemContainer<ContractResourcePrice>(
				ContractResourcePrice.class);
		provisionalPriceTable.setContainerDataSource(provisionalPriceContainer);

		Item provisionalPriceType = new Item();
		provisionalPriceType.setId(ItemConstants.ITEM_PROVISIONAL_PRICE);
		provisionalPriceContainer.addAll(
				contractresourcePriceService.findByContractResourceAndPriceType(resourceItem, provisionalPriceType));

		provisionalPriceTable.setPageLength(provisionalPriceTable.getItemIds().size());

		provisionalPriceTable.setColumnHeader("componentName", "Component Name");
		provisionalPriceTable.setColumnHeader("componentDetail", "Detail");
		provisionalPriceTable.setColumnHeader("uom", "UOM");
		provisionalPriceTable.setColumnHeader("precision", "Precision");
		provisionalPriceTable.setColumnHeader("floorPriceApplicable", StringConstants.Floor_Price_Applicable);
		provisionalPriceTable.setColumnHeader("action", "Action");

		provisionalPriceTable.addGeneratedColumn("uom", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				ContractResourcePrice elementData = (ContractResourcePrice) itemId;
				if (elementData.getUomType() == null)
					return new Label();
				else
					return new Label(elementData.getUomType().getName());
			}
		});
		provisionalPriceTable.addGeneratedColumn("floorPriceApplicable", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				ContractResourcePrice elementData = (ContractResourcePrice) itemId;
				CheckBox IsFloorPrice = new CheckBox();
				IsFloorPrice.setEnabled(false);
				IsFloorPrice.setValue(elementData.getIsFloorPrice());
				return IsFloorPrice;
			}
		});

		provisionalPriceTable.addGeneratedColumn("action", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {

				ContractResourcePrice elementData = (ContractResourcePrice) itemId;

				HorizontalLayout operationLayout = new HorizontalLayout();
				Button editBtn = new Button("Edit");
				editBtn.setStyleName("link");
				operationLayout.addComponents(editBtn);
				editBtn.addClickListener(e -> {
					// confirm状态求privisional price可以修改 BE-493
					AmendPriceComponentWindow editPriceComponentWindow = new AmendPriceComponentWindow(context);
					elementData.setResourcePriceQps(resourcePriceQPService.findByContractResourcePrice(elementData));
					editPriceComponentWindow.initValue(elementData, resourceItem);
					editPriceComponentWindow.setWidth("1500px");
					UI.getCurrent().addWindow(editPriceComponentWindow);
				});
				
				if(contract.getStatusId().getId() == ItemConstants.CONTRACT_STATUS_AMEND ||
					contract.getStatusId().getId() == ItemConstants.CONTRACT_STATUS_ContractAmendReject ||
					contract.getStatusId().getId() == ItemConstants.CONTRACT_STATUS_ContractRejected ||
					contract.getStatusId().getId() == ItemConstants.CONTRACT_STATUS_ContractDraft) {
					editBtn.setVisible(true);
				}else {
					editBtn.setVisible(false);
				}

				Button viewButton = new Button("View");
				viewButton.addClickListener(e -> {
					ViewPriceComponentWindow editPriceComponentWindow = new ViewPriceComponentWindow(context);
					List<ResourcePriceQp> qps = resourcePriceQPService.findByContractResourcePrice(elementData);
					elementData.setResourcePriceQps(qps);
					editPriceComponentWindow.initValue(elementData);
					editPriceComponentWindow.setWidth("800px");
					UI.getCurrent().addWindow(editPriceComponentWindow);
				});

				viewButton.setStyleName("link");
				operationLayout.addComponents(viewButton);

				return operationLayout;
			}
		});
		provisionalPriceTable.setVisibleColumns("componentName", "componentDetail", "uom", "precision",
				"floorPriceApplicable", "action");

		resourceLayout.addComponents(provisionalPriceTable);

		// 增加amend以后的数据
		if ((contract.getStatusId().getId() == ItemConstants.CONTRACT_STATUS_ContractAmend
				|| contract.getStatusId().getId() == ItemConstants.CONTRACT_STATUS_ContractAmendPost
				|| contract.getStatusId().getId() == ItemConstants.CONTRACT_STATUS_ContractAmendReject)
				&& amendResource != null && amendProvisionalPriceList != null && amendProvisionalPriceList.size() > 0) {
			Table amendProvisionalPriceTable = new Table();
			amendProvisionalPriceTable.addStyleName("erp-table erp-table-striped erp-table-border-red");
			amendProvisionalPriceTable.setCaption("Old Provisional Price");
			amendProvisionalPriceTable.setWidth("90%");
			BeanItemContainer<ContractResourcePriceAmend> amendProvisionalPriceContainer = new BeanItemContainer<ContractResourcePriceAmend>(
					ContractResourcePriceAmend.class);
			amendProvisionalPriceTable.setContainerDataSource(amendProvisionalPriceContainer);

			Item amendProvisionalPriceType = new Item();
			amendProvisionalPriceType.setId(ItemConstants.ITEM_PROVISIONAL_PRICE);

			// 在amend状态下 增加显示新的价格信息
			amendProvisionalPriceContainer.addAll(amendProvisionalPriceList);

			amendProvisionalPriceTable.setPageLength(amendProvisionalPriceTable.getItemIds().size());

			amendProvisionalPriceTable.setColumnHeader("componentName", "Component Name");
			amendProvisionalPriceTable.setColumnHeader("componentDetail", "Detail");
			amendProvisionalPriceTable.setColumnHeader("uom", "UOM");
			amendProvisionalPriceTable.setColumnHeader("precision", "Precision");
			amendProvisionalPriceTable.setColumnHeader("floorPriceApplicable", StringConstants.Floor_Price_Applicable);
			amendProvisionalPriceTable.setColumnHeader("action", "Action");

			amendProvisionalPriceTable.addGeneratedColumn("uom", new ColumnGenerator() {
				@Override
				public Object generateCell(final Table source, final Object itemId, Object columnId) {
					ContractResourcePriceAmend elementData = (ContractResourcePriceAmend) itemId;
					if (elementData.getUomType() == null)
						return new Label();
					else
						return new Label(elementData.getUomType().getName());
				}
			});
			amendProvisionalPriceTable.addGeneratedColumn("floorPriceApplicable", new ColumnGenerator() {
				@Override
				public Object generateCell(final Table source, final Object itemId, Object columnId) {
					ContractResourcePriceAmend elementData = (ContractResourcePriceAmend) itemId;
					CheckBox IsFloorPrice = new CheckBox();
					IsFloorPrice.setEnabled(false);
					IsFloorPrice.setValue(elementData.getIsFloorPrice());
					return IsFloorPrice;
				}
			});

			amendProvisionalPriceTable.addGeneratedColumn("action", new ColumnGenerator() {
				@Override
				public Object generateCell(final Table source, final Object itemId, Object columnId) {

					ContractResourcePriceAmend elementData = (ContractResourcePriceAmend) itemId;
					ContractResourcePrice element = new ContractResourcePrice();
					BeanUtils.copyProperties(elementData, element);
					HorizontalLayout operationLayout = new HorizontalLayout();
					Button editButton = new Button("View");
					editButton.addClickListener(e -> {
						ViewPriceComponentWindow editPriceComponentWindow = new ViewPriceComponentWindow(context);
						List<ResourcePriceQpAmend> amendQps = resourcePriceQpAmendService
								.findByPriceId(elementData.getId());
						List<ResourcePriceQp> qps = new ArrayList<ResourcePriceQp>();
						for (ResourcePriceQpAmend amendQp : amendQps) {
							ResourcePriceQp qp = new ResourcePriceQp();
							BeanUtils.copyProperties(amendQp, qp);
							qps.add(qp);
						}
						element.setResourcePriceQps(qps);
						editPriceComponentWindow.initValue(element);
						editPriceComponentWindow.setWidth("800px");
						UI.getCurrent().addWindow(editPriceComponentWindow);
					});

					editButton.setStyleName("link");
					operationLayout.addComponents(editButton);

					return operationLayout;
				}
			});
			amendProvisionalPriceTable.setVisibleColumns("componentName", "componentDetail", "uom", "precision",
					"floorPriceApplicable", "action");

			resourceLayout.addComponents(amendProvisionalPriceTable);

		}

		Table finalPriceTable = new Table();
		finalPriceTable.addStyleName("erp-table erp-table-striped");
		finalPriceTable.setCaption("Final Price");
		finalPriceTable.setWidth("90%");
		BeanItemContainer finalPriceContainer = new BeanItemContainer<ContractResourcePrice>(
				ContractResourcePrice.class);
		finalPriceTable.setContainerDataSource(finalPriceContainer);
		finalPriceTable.setColumnHeader("componentName", "Component Name");
		finalPriceTable.setColumnHeader("componentDetail", "Detail");
		finalPriceTable.setColumnHeader("uom", "UOM");
		finalPriceTable.setColumnHeader("precision", "Precision");
		finalPriceTable.setColumnHeader("floorPriceApplicable", StringConstants.Floor_Price_Applicable);
		finalPriceTable.setColumnHeader("action", "Action");

		Item finalPriceType = new Item();
		finalPriceType.setId(ItemConstants.ITEM_FINAL_PRICE);
		finalPriceContainer
				.addAll(contractresourcePriceService.findByContractResourceAndPriceType(resourceItem, finalPriceType));
		finalPriceTable.setPageLength(finalPriceTable.getItemIds().size());

		finalPriceTable.addGeneratedColumn("uom", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				ContractResourcePrice elementData = (ContractResourcePrice) itemId;
				if (elementData.getUomType() != null)
					return new Label(elementData.getUomType().getName());
				else
					return new Label();
			}
		});
		finalPriceTable.addGeneratedColumn("floorPriceApplicable", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				ContractResourcePrice elementData = (ContractResourcePrice) itemId;
				CheckBox IsFloorPrice = new CheckBox();
				IsFloorPrice.setEnabled(false);
				IsFloorPrice.setValue(elementData.getIsFloorPrice());
				return IsFloorPrice;
			}
		});

		finalPriceTable.addGeneratedColumn("action", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				ContractResourcePrice elementData = (ContractResourcePrice) itemId;
				HorizontalLayout operationLayout = new HorizontalLayout();

				Button editBtn = new Button("Edit");
				editBtn.setStyleName("link");
				operationLayout.addComponents(editBtn);
				editBtn.addClickListener(e -> {
					// confirm状态求privisional price可以修改 BE-493
					AmendPriceComponentWindow editPriceComponentWindow = new AmendPriceComponentWindow(context);
					editPriceComponentWindow.initValue(elementData, resourceItem);
					editPriceComponentWindow.setWidth("1500px");
					UI.getCurrent().addWindow(editPriceComponentWindow);
				});
				
				if(contract.getStatusId().getId() == ItemConstants.CONTRACT_STATUS_AMEND ||
						contract.getStatusId().getId() == ItemConstants.CONTRACT_STATUS_ContractAmendReject ||
						contract.getStatusId().getId() == ItemConstants.CONTRACT_STATUS_ContractRejected ||
						contract.getStatusId().getId() == ItemConstants.CONTRACT_STATUS_ContractDraft) {
						editBtn.setVisible(true);
					}else {
						editBtn.setVisible(false);
					}

				Button editButton = new Button("View");
				editButton.addClickListener(e -> {
					ViewPriceComponentWindow editPriceComponentWindow = new ViewPriceComponentWindow(context);

					List<ResourcePriceQp> qps = resourcePriceQPService.findByContractResourcePrice(elementData);
					elementData.setResourcePriceQps(qps);

					// List<ResourcePriceQpAmend> amendpriceQpList =
					// resourcePriceQpAmendService.findByPriceId(elementData.getId());
					// List<ResourcePriceQp> resourcePriceQps = new
					// ArrayList<ResourcePriceQp>();
					// for (ResourcePriceQpAmend
					// priceQpAmend:amendpriceQpList){
					// ResourcePriceQp priceQp = new ResourcePriceQp();
					// BeanUtils.copyProperties(priceQpAmend, priceQp);
					// resourcePriceQps.add(priceQp);
					// }
					// elementData.setResourcePriceQps(resourcePriceQps
					// );

					editPriceComponentWindow.initValue(elementData);
					editPriceComponentWindow.setWidth("800px");
					UI.getCurrent().addWindow(editPriceComponentWindow);
				});

				editButton.setStyleName("link");
				operationLayout.addComponents(editButton);

				return operationLayout;
			}
		});
		finalPriceTable.setVisibleColumns("componentName", "componentDetail", "uom", "precision",
				"floorPriceApplicable", "action");

		resourceLayout.addComponents(finalPriceTable);

		if ((contract.getStatusId().getId() == ItemConstants.CONTRACT_STATUS_ContractAmend
				|| contract.getStatusId().getId() == ItemConstants.CONTRACT_STATUS_ContractAmendPost
				|| contract.getStatusId().getId() == ItemConstants.CONTRACT_STATUS_ContractAmendReject)
				&& amendResource != null && amendFinalPriceList != null && amendFinalPriceList.size() > 0) {

			// amend以后的数据展示
			Table amendFinalPriceTable = new Table();
			amendFinalPriceTable.addStyleName("erp-table erp-table-striped erp-table-border-red");
			amendFinalPriceTable.setCaption("Old Final Price");
			amendFinalPriceTable.setWidth("90%");
			BeanItemContainer<ContractResourcePriceAmend> amendFinalPriceContainer = new BeanItemContainer<ContractResourcePriceAmend>(
					ContractResourcePriceAmend.class);
			amendFinalPriceTable.setContainerDataSource(amendFinalPriceContainer);
			amendFinalPriceTable.setColumnHeader("componentName", "Component Name");
			amendFinalPriceTable.setColumnHeader("componentDetail", "Detail");
			amendFinalPriceTable.setColumnHeader("uom", "UOM");
			amendFinalPriceTable.setColumnHeader("precision", "Precision");
			amendFinalPriceTable.setColumnHeader("floorPriceApplicable", StringConstants.Floor_Price_Applicable);

			amendFinalPriceTable.setColumnHeader("action", "Action");

			amendFinalPriceContainer.addAll(amendFinalPriceList);

			Item amendFinalPriceType = new Item();
			amendFinalPriceType.setId(ItemConstants.ITEM_FINAL_PRICE);
			amendFinalPriceTable.setPageLength(amendFinalPriceTable.getItemIds().size());

			amendFinalPriceTable.addGeneratedColumn("uom", new ColumnGenerator() {
				@Override
				public Object generateCell(final Table source, final Object itemId, Object columnId) {
					ContractResourcePriceAmend elementData = (ContractResourcePriceAmend) itemId;
					if (elementData.getUomType() != null)
						return new Label(elementData.getUomType().getName());
					else
						return new Label();
				}
			});
			amendFinalPriceTable.addGeneratedColumn("floorPriceApplicable", new ColumnGenerator() {
				@Override
				public Object generateCell(final Table source, final Object itemId, Object columnId) {
					ContractResourcePriceAmend elementData = (ContractResourcePriceAmend) itemId;
					CheckBox IsFloorPrice = new CheckBox();
					IsFloorPrice.setEnabled(false);
					IsFloorPrice.setValue(elementData.getIsFloorPrice());
					return IsFloorPrice;
				}
			});

			amendFinalPriceTable.addGeneratedColumn("action", new ColumnGenerator() {
				@Override
				public Object generateCell(final Table source, final Object itemId, Object columnId) {
					ContractResourcePriceAmend amendElementData = (ContractResourcePriceAmend) itemId;
					ContractResourcePrice elementData = new ContractResourcePrice();
					BeanUtils.copyProperties(amendElementData, elementData);

					HorizontalLayout operationLayout = new HorizontalLayout();
					Button editButton = new Button("View");
					editButton.addClickListener(e -> {
						ViewPriceComponentWindow editPriceComponentWindow = new ViewPriceComponentWindow(context);
						List<ResourcePriceQpAmend> amendpriceQpList = resourcePriceQpAmendService
								.findByPriceId(elementData.getId());

						List<ResourcePriceQp> resourcePriceQps = new ArrayList<ResourcePriceQp>();
						for (ResourcePriceQpAmend priceQpAmend : amendpriceQpList) {
							ResourcePriceQp priceQp = new ResourcePriceQp();
							BeanUtils.copyProperties(priceQpAmend, priceQp);
							resourcePriceQps.add(priceQp);
						}

						elementData.setResourcePriceQps(resourcePriceQps);
						editPriceComponentWindow.initValue(elementData);
						editPriceComponentWindow.setWidth("800px");
						UI.getCurrent().addWindow(editPriceComponentWindow);
					});

					editButton.setStyleName("link");
					operationLayout.addComponents(editButton);

					return operationLayout;
				}
			});
			amendFinalPriceTable.setVisibleColumns("componentName", "componentDetail", "uom", "precision",
					"floorPriceApplicable", "action");

			resourceLayout.addComponents(amendFinalPriceTable);
		}
		
		Table freightPriceTable = new Table();
		
		boolean freightIsVisible = false;
		if (resourceItem.getIncoterms() != null 
				&& resourceItem.getIncoterms().getId() == ItemEnum.getInstance().INCORTERM_TYPE_FOB.getId()) {
			freightIsVisible = true;
		}
		freightPriceTable.setVisible(freightIsVisible);

		BeanItemContainer freightPriceContainer = new BeanItemContainer<ContractResourcePrice>(
				ContractResourcePrice.class);
		
		Item freightPriceType = ItemEnum.getInstance().FREIGHT_PRICE.getItem();
		freightPriceContainer.addAll(
				contractresourcePriceService.findByContractResourceAndPriceType(resourceItem, freightPriceType));
		
		freightPriceTable.addStyleName("erp-table erp-table-striped");
		freightPriceTable.setCaption("Freight Price");
		freightPriceTable.setWidth("90%");
		
		freightPriceTable.setContainerDataSource(freightPriceContainer);

		freightPriceTable.setPageLength(freightPriceTable.getItemIds().size());

		freightPriceTable.setColumnHeader("componentName", "Component Name");
		freightPriceTable.setColumnHeader("componentDetail", "Detail");
		freightPriceTable.setColumnHeader("uom", "UOM");
		freightPriceTable.setColumnHeader("precision", "Precision");
		freightPriceTable.setColumnHeader("floorPriceApplicable", StringConstants.Floor_Price_Applicable);
		freightPriceTable.setColumnHeader("action", "Action");

		freightPriceTable.addGeneratedColumn("uom", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				ContractResourcePrice elementData = (ContractResourcePrice) itemId;
				if (elementData.getUomType() == null)
					return new Label();
				else
					return new Label(elementData.getUomType().getName());
			}
		});
		freightPriceTable.addGeneratedColumn("floorPriceApplicable", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				ContractResourcePrice elementData = (ContractResourcePrice) itemId;
				CheckBox IsFloorPrice = new CheckBox();
				IsFloorPrice.setEnabled(false);
				IsFloorPrice.setValue(elementData.getIsFloorPrice());
				return IsFloorPrice;
			}
		});

		freightPriceTable.addGeneratedColumn("action", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {

				ContractResourcePrice elementData = (ContractResourcePrice) itemId;

				HorizontalLayout operationLayout = new HorizontalLayout();
				Button editBtn = new Button("Edit");
				editBtn.setStyleName("link");
				operationLayout.addComponents(editBtn);
				editBtn.addClickListener(e -> {
					// confirm状态求privisional price可以修改 BE-493
					AmendPriceComponentWindow editPriceComponentWindow = new AmendPriceComponentWindow(context);
					elementData.setResourcePriceQps(resourcePriceQPService.findByContractResourcePrice(elementData));
					editPriceComponentWindow.initValue(elementData, resourceItem);
					editPriceComponentWindow.setWidth("1500px");
					UI.getCurrent().addWindow(editPriceComponentWindow);
				});

				if(contract.getStatusId().getId() == ItemConstants.CONTRACT_STATUS_AMEND ||
						contract.getStatusId().getId() == ItemConstants.CONTRACT_STATUS_ContractAmendReject ||
						contract.getStatusId().getId() == ItemConstants.CONTRACT_STATUS_ContractRejected ||
						contract.getStatusId().getId() == ItemConstants.CONTRACT_STATUS_ContractDraft) {
						editBtn.setVisible(true);
					}else {
						editBtn.setVisible(false);
					}
				
				Button viewButton = new Button("View");
				viewButton.addClickListener(e -> {
					ViewPriceComponentWindow editPriceComponentWindow = new ViewPriceComponentWindow(context);
					List<ResourcePriceQp> qps = resourcePriceQPService.findByContractResourcePrice(elementData);
					elementData.setResourcePriceQps(qps);
					editPriceComponentWindow.initValue(elementData);
					editPriceComponentWindow.setWidth("800px");
					UI.getCurrent().addWindow(editPriceComponentWindow);
				});

				viewButton.setStyleName("link");
				operationLayout.addComponents(viewButton);

				return operationLayout;
			}
		});
		freightPriceTable.setVisibleColumns("componentName", "componentDetail", "uom", "precision",
				"floorPriceApplicable", "action");

		resourceLayout.addComponents(freightPriceTable);
		
		// 增加amend以后的数据
		if ((contract.getStatusId().getId() == ItemConstants.CONTRACT_STATUS_ContractAmend
				|| contract.getStatusId().getId() == ItemConstants.CONTRACT_STATUS_ContractAmendPost
				|| contract.getStatusId().getId() == ItemConstants.CONTRACT_STATUS_ContractAmendReject)
				&& amendResource != null && amendProvisionalPriceList != null && amendProvisionalPriceList.size() > 0) {
			Table amendFreightPriceTable = new Table();
			
			amendFreightPriceTable.setVisible(freightIsVisible);
			
			BeanItemContainer<ContractResourcePriceAmend> amendFreightPriceContainer = new BeanItemContainer<ContractResourcePriceAmend>(
					ContractResourcePriceAmend.class);
			
			// 在amend状态下 增加显示新的价格信息
			amendFreightPriceContainer.addAll(amendFreightPriceList);
						
			amendFreightPriceTable.addStyleName("erp-table erp-table-striped erp-table-border-red");
			amendFreightPriceTable.setCaption("Old Freight Price");
			amendFreightPriceTable.setWidth("90%");
			
			amendFreightPriceTable.setContainerDataSource(amendFreightPriceContainer);

			amendFreightPriceTable.setPageLength(amendFreightPriceTable.getItemIds().size());

			amendFreightPriceTable.setColumnHeader("componentName", "Component Name");
			amendFreightPriceTable.setColumnHeader("componentDetail", "Detail");
			amendFreightPriceTable.setColumnHeader("uom", "UOM");
			amendFreightPriceTable.setColumnHeader("precision", "Precision");
			amendFreightPriceTable.setColumnHeader("floorPriceApplicable", StringConstants.Floor_Price_Applicable);
			amendFreightPriceTable.setColumnHeader("action", "Action");

			amendFreightPriceTable.addGeneratedColumn("uom", new ColumnGenerator() {
				@Override
				public Object generateCell(final Table source, final Object itemId, Object columnId) {
					ContractResourcePriceAmend elementData = (ContractResourcePriceAmend) itemId;
					if (elementData.getUomType() == null)
						return new Label();
					else
						return new Label(elementData.getUomType().getName());
				}
			});
			amendFreightPriceTable.addGeneratedColumn("floorPriceApplicable", new ColumnGenerator() {
				@Override
				public Object generateCell(final Table source, final Object itemId, Object columnId) {
					ContractResourcePriceAmend elementData = (ContractResourcePriceAmend) itemId;
					CheckBox IsFloorPrice = new CheckBox();
					IsFloorPrice.setEnabled(false);
					IsFloorPrice.setValue(elementData.getIsFloorPrice());
					return IsFloorPrice;
				}
			});

			amendFreightPriceTable.addGeneratedColumn("action", new ColumnGenerator() {
				@Override
				public Object generateCell(final Table source, final Object itemId, Object columnId) {

					ContractResourcePriceAmend elementData = (ContractResourcePriceAmend) itemId;
					ContractResourcePrice element = new ContractResourcePrice();
					BeanUtils.copyProperties(elementData, element);
					HorizontalLayout operationLayout = new HorizontalLayout();
					Button editButton = new Button("View");
					editButton.addClickListener(e -> {
						ViewPriceComponentWindow editPriceComponentWindow = new ViewPriceComponentWindow(context);
						List<ResourcePriceQpAmend> amendQps = resourcePriceQpAmendService
								.findByPriceId(elementData.getId());
						List<ResourcePriceQp> qps = new ArrayList<ResourcePriceQp>();
						for (ResourcePriceQpAmend amendQp : amendQps) {
							ResourcePriceQp qp = new ResourcePriceQp();
							BeanUtils.copyProperties(amendQp, qp);
							qps.add(qp);
						}
						element.setResourcePriceQps(qps);
						editPriceComponentWindow.initValue(element);
						editPriceComponentWindow.setWidth("800px");
						UI.getCurrent().addWindow(editPriceComponentWindow);
					});

					editButton.setStyleName("link");
					operationLayout.addComponents(editButton);

					return operationLayout;
				}
			});
			amendFreightPriceTable.setVisibleColumns("componentName", "componentDetail", "uom", "precision",
					"floorPriceApplicable", "action");

			resourceLayout.addComponents(amendFreightPriceTable);

		}
		
		Table commissionPriceTable = new Table();
		
		BeanItemContainer commissionPriceContainer = new BeanItemContainer<ContractResourcePrice>(
				ContractResourcePrice.class);
		
		Item commissionPriceType = ItemEnum.getInstance().COMMISION_PRICE.getItem();
		commissionPriceContainer.addAll(
				contractresourcePriceService.findByContractResourceAndPriceType(resourceItem, commissionPriceType));
		
		commissionPriceTable.addStyleName("erp-table erp-table-striped");
		commissionPriceTable.setCaption("Commission Price");
		commissionPriceTable.setWidth("90%");
		
		commissionPriceTable.setContainerDataSource(commissionPriceContainer);

		commissionPriceTable.setPageLength(commissionPriceTable.getItemIds().size());

		commissionPriceTable.setColumnHeader("componentName", "Component Name");
		commissionPriceTable.setColumnHeader("componentDetail", "Detail");
		commissionPriceTable.setColumnHeader("uom", "UOM");
		commissionPriceTable.setColumnHeader("precision", "Precision");
		commissionPriceTable.setColumnHeader("floorPriceApplicable", StringConstants.Floor_Price_Applicable);
		commissionPriceTable.setColumnHeader("action", "Action");

		commissionPriceTable.addGeneratedColumn("uom", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				ContractResourcePrice elementData = (ContractResourcePrice) itemId;
				if (elementData.getUomType() == null)
					return new Label();
				else
					return new Label(elementData.getUomType().getName());
			}
		});
		commissionPriceTable.addGeneratedColumn("floorPriceApplicable", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				ContractResourcePrice elementData = (ContractResourcePrice) itemId;
				CheckBox IsFloorPrice = new CheckBox();
				IsFloorPrice.setEnabled(false);
				IsFloorPrice.setValue(elementData.getIsFloorPrice());
				return IsFloorPrice;
			}
		});

		commissionPriceTable.addGeneratedColumn("action", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {

				ContractResourcePrice elementData = (ContractResourcePrice) itemId;

				HorizontalLayout operationLayout = new HorizontalLayout();
				Button editBtn = new Button("Edit");
				editBtn.setStyleName("link");
				operationLayout.addComponents(editBtn);
				
				editBtn.addClickListener(e -> {
					// confirm状态求privisional price可以修改 BE-493
					AmendPriceComponentWindow editPriceComponentWindow = new AmendPriceComponentWindow(context);
					elementData.setResourcePriceQps(resourcePriceQPService.findByContractResourcePrice(elementData));
					editPriceComponentWindow.initValue(elementData, resourceItem);
					editPriceComponentWindow.setWidth("1500px");
					UI.getCurrent().addWindow(editPriceComponentWindow);
				});

				if(contract.getStatusId().getId() == ItemConstants.CONTRACT_STATUS_AMEND ||
						contract.getStatusId().getId() == ItemConstants.CONTRACT_STATUS_ContractAmendReject ||
						contract.getStatusId().getId() == ItemConstants.CONTRACT_STATUS_ContractRejected ||
						contract.getStatusId().getId() == ItemConstants.CONTRACT_STATUS_ContractDraft) {
						editBtn.setVisible(true);
					}else {
						editBtn.setVisible(false);
					}
				
				Button viewButton = new Button("View");
				viewButton.addClickListener(e -> {
					ViewPriceComponentWindow editPriceComponentWindow = new ViewPriceComponentWindow(context);
					List<ResourcePriceQp> qps = resourcePriceQPService.findByContractResourcePrice(elementData);
					elementData.setResourcePriceQps(qps);
					editPriceComponentWindow.initValue(elementData);
					editPriceComponentWindow.setWidth("800px");
					UI.getCurrent().addWindow(editPriceComponentWindow);
				});

				viewButton.setStyleName("link");
				operationLayout.addComponents(viewButton);

				return operationLayout;
			}
		});
		
		commissionPriceTable.setVisibleColumns("componentName", "componentDetail", "uom", "precision",
				"floorPriceApplicable", "action");

		resourceLayout.addComponents(commissionPriceTable);
		
		// 增加amend以后的数据
		if ((contract.getStatusId().getId() == ItemConstants.CONTRACT_STATUS_ContractAmend
				|| contract.getStatusId().getId() == ItemConstants.CONTRACT_STATUS_ContractAmendPost
				|| contract.getStatusId().getId() == ItemConstants.CONTRACT_STATUS_ContractAmendReject)
				&& amendResource != null && amendProvisionalPriceList != null && amendProvisionalPriceList.size() > 0) {
			Table amendCommissionPriceTable = new Table();
			
			BeanItemContainer<ContractResourcePriceAmend> amendCommissionPriceContainer = new BeanItemContainer<ContractResourcePriceAmend>(
					ContractResourcePriceAmend.class);
			
			// 在amend状态下 增加显示新的价格信息
			amendCommissionPriceContainer.addAll(amendCommissionPriceList);
						
			amendCommissionPriceTable.addStyleName("erp-table erp-table-striped erp-table-border-red");
			amendCommissionPriceTable.setCaption("Old Commission Price");
			amendCommissionPriceTable.setWidth("90%");
			
			amendCommissionPriceTable.setContainerDataSource(amendCommissionPriceContainer);

			amendCommissionPriceTable.setPageLength(amendCommissionPriceTable.getItemIds().size());

			amendCommissionPriceTable.setColumnHeader("componentName", "Component Name");
			amendCommissionPriceTable.setColumnHeader("componentDetail", "Detail");
			amendCommissionPriceTable.setColumnHeader("uom", "UOM");
			amendCommissionPriceTable.setColumnHeader("precision", "Precision");
			amendCommissionPriceTable.setColumnHeader("floorPriceApplicable", StringConstants.Floor_Price_Applicable);
			amendCommissionPriceTable.setColumnHeader("action", "Action");

			amendCommissionPriceTable.addGeneratedColumn("uom", new ColumnGenerator() {
				@Override
				public Object generateCell(final Table source, final Object itemId, Object columnId) {
					ContractResourcePriceAmend elementData = (ContractResourcePriceAmend) itemId;
					if (elementData.getUomType() == null)
						return new Label();
					else
						return new Label(elementData.getUomType().getName());
				}
			});
			amendCommissionPriceTable.addGeneratedColumn("floorPriceApplicable", new ColumnGenerator() {
				@Override
				public Object generateCell(final Table source, final Object itemId, Object columnId) {
					ContractResourcePriceAmend elementData = (ContractResourcePriceAmend) itemId;
					CheckBox IsFloorPrice = new CheckBox();
					IsFloorPrice.setEnabled(false);
					IsFloorPrice.setValue(elementData.getIsFloorPrice());
					return IsFloorPrice;
				}
			});

			amendCommissionPriceTable.addGeneratedColumn("action", new ColumnGenerator() {
				@Override
				public Object generateCell(final Table source, final Object itemId, Object columnId) {

					ContractResourcePriceAmend elementData = (ContractResourcePriceAmend) itemId;
					ContractResourcePrice element = new ContractResourcePrice();
					BeanUtils.copyProperties(elementData, element);
					HorizontalLayout operationLayout = new HorizontalLayout();
					Button editButton = new Button("View");
					editButton.addClickListener(e -> {
						ViewPriceComponentWindow editPriceComponentWindow = new ViewPriceComponentWindow(context);
						List<ResourcePriceQpAmend> amendQps = resourcePriceQpAmendService
								.findByPriceId(elementData.getId());
						List<ResourcePriceQp> qps = new ArrayList<ResourcePriceQp>();
						for (ResourcePriceQpAmend amendQp : amendQps) {
							ResourcePriceQp qp = new ResourcePriceQp();
							BeanUtils.copyProperties(amendQp, qp);
							qps.add(qp);
						}
						element.setResourcePriceQps(qps);
						editPriceComponentWindow.initValue(element);
						editPriceComponentWindow.setWidth("800px");
						UI.getCurrent().addWindow(editPriceComponentWindow);
					});

					editButton.setStyleName("link");
					operationLayout.addComponents(editButton);

					return operationLayout;
				}
			});
			amendCommissionPriceTable.setVisibleColumns("componentName", "componentDetail", "uom", "precision",
					"floorPriceApplicable", "action");

			resourceLayout.addComponents(amendCommissionPriceTable);

		}

		// 草稿状态的 合同/意向 下的资源增加 clone按钮、(草稿状态下clone按钮出现、其余状态下不出现)
		if (contract.getStatusId().getId() == ItemConstants.CONTRACT_STATUS_ContractDraft
				|| contract.getStatusId().getId() == ItemConstants.CONTRACT_STATUS_ContractRejected
				|| contract.getStatusId().getId() == ItemConstants.CONTRACT_STATUS_ContractAmend
				|| contract.getStatusId().getId() == ItemConstants.CONTRACT_STATUS_ContractAmendReject) {
			ConfirmButton btnClone = new ConfirmButton(StringConstants.Clone, StringConstants.CONFIRM_CLONE);
			commodityInfoPanel.addHeaderComponents(btnClone);
			btnClone.addStyleName("erp-btn erp-primary");
			// Clone按钮的点击事件、
			btnClone.addClickListener(e -> {
				cloneResource(resourceItem);
				NotificationUtil.success("Cloning success!");
			});
		}

		Button commEdit = new Button("Edit");
		commEdit.addStyleName("erp-btn erp-primary");
		// commoperation.addComponent(commEdit);
		// commoperation.setComponentAlignment(commEdit,
		// Alignment.MIDDLE_LEFT);
		commodityInfoPanel.addHeaderComponents(commEdit);
		// 子项的编辑按钮

		commEdit.addClickListener(e -> {
			addShipPartyWindow = new AddCommodityWindow(context);
			addShipPartyWindow.setWidth("1000");

			addShipPartyWindow.initData(resourceItem);
			addShipPartyWindow.addCloseListener(new CloseListener() {

				@Override
				public void windowClose(CloseEvent e) {
					addShipPartyWindow.clearList();

				}
			});

			UI.getCurrent().addWindow(addShipPartyWindow);
		});

		if (resourceItem.getContract().getRoleId().equals(ItemEnum.getInstance().CONTRACT_ROLE_BUYER.getItem()))
			commodityInfoPanel.addHeaderComponents(buildSendEmailBtn(resourceItem));

		// 更新RMB sales，人民币销售
		Button updateRmbSalesBtn = new Button(StringConstants.COMMENTS);
		updateRmbSalesBtn.addStyleName("erp-btn erp-primary");
		commodityInfoPanel.addHeaderComponents(updateRmbSalesBtn);
		updateRmbSalesBtn.addClickListener(e -> {
			Window window = context.getBean(UpdateRmbSalesWindow.class, resourceItem);
			window.addCloseListener(new CloseListener() {
				@Override
				public void windowClose(CloseEvent e) {
					buildResourceInfo();
				}
			});
			UI.getCurrent().addWindow(window);

		});

		ConfirmButton commDel = new ConfirmButton(StringConstants.DELETE, StringConstants.CONFIRM_DELETE);
		commDel.addStyleName("erp-btn erp-secondary");
		// commoperation.addComponent(commDel);
		// commoperation.setComponentAlignment(commDel,
		// Alignment.MIDDLE_LEFT);
		commodityInfoPanel.addHeaderComponents(commDel);
		commDel.addClickListener(e -> {
			deleteContractResource(resourceItem);
		});

		if (contract.getStatusId().getId() == ItemConstants.CONTRACT_STATUS_ContractDraft
				|| contract.getStatusId().getId() == ItemConstants.CONTRACT_STATUS_ContractRejected
				|| contract.getStatusId().getId() == ItemConstants.CONTRACT_STATUS_ContractAmend
				|| contract.getStatusId().getId() == ItemConstants.CONTRACT_STATUS_ContractAmendReject) {
			commEdit.setVisible(true);
			commDel.setVisible(true);
		} else {
			commEdit.setVisible(false);
			commDel.setVisible(false);
		}

		if (contract.getRoleId().getId() == ItemConstants.ITEM_ROLE_BUYER) {
			LCRequest lcrequest = lcRequestService.findByResource(resourceItem);
			// Request LC
			if (lcrequest == null) {
				Button requestLc = new Button(StringConstants.REQUEST_LC);
				requestLc.addStyleName("erp-btn erp-secondary");
				commodityInfoPanel.addHeaderComponents(requestLc);
				requestLc.addClickListener(e -> {
					RequestLCView lcrequestView = new RequestLCView(context);
					lcrequestView.initData(resourceItem);
					lcrequestView.setWidth("400px");
					UI.getCurrent().addWindow(lcrequestView);
				});
			} else {
				Button requestLc = new Button(StringConstants.EDIT_LC);
				requestLc.addStyleName("erp-btn erp-secondary");
				commodityInfoPanel.addHeaderComponents(requestLc);
				requestLc.addClickListener(e -> {
					EditLCView lcrequestView = new EditLCView(context);
					lcrequestView.initData(lcrequest);
					lcrequestView.setWidth("400px");
					UI.getCurrent().addWindow(lcrequestView);
				});
			}
		}
		return resourceLayout;
	}

	private Button buildSendEmailBtn(Contractresource resource) {
		Button btn = new Button(StringConstants.EMAIL);
		btn.addStyleName("erp-btn erp-primary");
		btn.addClickListener((e) -> {
			SendEmailWindow window = context.getBean(SendEmailWindow.class,
					emailDataSourceHelper.buildEmailDataSource(resource));
			String emailList = ItemEnum.getInstance().EMAIL_RECEIVER_DEFAULT_RECEIVER.getItem().getDescription();
			
			Commodity commodity = commodityService.findById(resource.getCommodityId());
			
			if(commodity.getDescription().contains("生铁")||commodity.getDescription().contains("HBI")||commodity.getDescription().contains("方坯")) {
				emailList = emailList + "; "+ItemEnum.getInstance().EMAIL_RECEIVER_PIGIRON.getItem().getDescription();
			}
			
			window.setAddress(emailList);
			
			if(resource.getContract().getProfitCenter()!=null&&resource.getContract().getProfitCenter().getTeamEmail()!=null) {
				window.setCCAddress(resource.getContract().getProfitCenter().getTeamEmail());
			}
			
			UI.getCurrent().addWindow(window);
		});
		return btn;
	}

	// 刷新附件表格
	private List<Item> updateTable() {
		List<Item> typeList = new ArrayList<Item>();
		List<Item> list = itemService.findByGroup(ItemConstants.GROUP_ATTACHMENT_TYPE);
		for (Item item : list) {
			if (item.getId() == ItemConstants.ITEM_COST_DRAFT
					|| item.equals(ItemEnum.getInstance().ATTACHMENT_TYPE_CONTRACT_DRAFT.getItem())
					|| item.equals(ItemEnum.getInstance().ATTACHMENT_TYPE_CONTRACT_SIGNED.getItem())
					|| item.equals(ItemEnum.getInstance().ATTACHMENT_TYPE_LOADING_DOCS.getItem())
					|| item.equals(ItemEnum.getInstance().ATTACHMENT_TYPE_PRESENTED_DOCS.getItem())
					|| item.equals(ItemEnum.getInstance().ATTACHMENT_TYPE_CIQ.getItem())
					|| item.equals(ItemEnum.getInstance().ATTACHMENT_TYPE_PRO_INVOICE.getItem())
					|| item.equals(ItemEnum.getInstance().ATTACHMENT_TYPE_PA_INVOICE.getItem())
					|| item.equals(ItemEnum.getInstance().ATTACHMENT_TYPE_FINAL_INVOICE.getItem())
					|| item.equals(ItemEnum.getInstance().ATTACHMENT_TYPE_INVOICE.getItem())
					|| item.equals(ItemEnum.getInstance().ATTACHMENT_TYPE_LAYTIME.getItem())
					|| item.equals(ItemEnum.getInstance().ATTACHMENT_TYPE_FRTDIFF.getItem())) {
				typeList.add(item);
			}
		}
		return typeList;
	}

	// zcx 克隆资源
	private void cloneResource(Contractresource resourceItem) {
		// 查询出当前资源
		Contractresource contractresource = (Contractresource) contractresourceService.findById(resourceItem.getId());
		contractresource.setId(null);
		// 生成资源编号
		String contractResourceCode = contractresourceService.findResourceRef(contract, commodityService.findById(resourceItem.getCommodityId()));
		contractresource.setResourceRef(contractResourceCode);
		// 克隆商品资源信息、
		contractresourceService.save(contractresource);

		List<CommodityTypicalValue> typicalValueList = commodityTypicalValueService
				.findByCommodityId(resourceItem.getCommodityId());

		BigDecimal waterValue = new BigDecimal("0");

		for (CommodityTypicalValue typicalValue : typicalValueList) {
			ResourceComponent resourcecomponent = new ResourceComponent();
			resourcecomponent.setContractresource(resourceItem);
			Item contractEvent = new Item();
			contractEvent.setId(ItemConstants.ITEM_CONTRACT);
			ContractShipmentEvent contractShipEvent = contractShipmentEventService
					.findByContractAndEventId(resourceItem.getContract(), contractEvent);
			resourcecomponent.setEvent(contractShipEvent);
			resourcecomponent.setPriceComponent(typicalValue.getPriceComponent());
			if (typicalValue.getStandardValue() != null && NumberUtils.isFloatNumber(typicalValue.getStandardValue()))
				resourcecomponent.setValue(new BigDecimal(typicalValue.getStandardValue()));
			if (typicalValue.getMaxValue() != null && NumberUtils.isFloatNumber(typicalValue.getMaxValue()))
				resourcecomponent.setMaxValue(new BigDecimal(typicalValue.getMaxValue()));
			if (typicalValue.getMinValue() != null && NumberUtils.isFloatNumber(typicalValue.getMinValue()))
				resourcecomponent.setMinValue(new BigDecimal(typicalValue.getMinValue()));
			resourcecomponent.setComponentValueStage("Contract Value");
			resourceComponentService.save(resourcecomponent);
			if (typicalValue.getPriceComponent().getId() == ItemConstants.PRICE_INDEX_Moisture) {
				if(typicalValue.getStandardValue()!=null) {
					waterValue = new BigDecimal(typicalValue.getStandardValue());
				}else if(typicalValue.getMaxValue()!=null) {
					waterValue = new BigDecimal(typicalValue.getMaxValue());
				}else if(typicalValue.getMinValue()!=null) {
					waterValue = new BigDecimal(typicalValue.getMinValue());
				}
			}
		}

		if (resourceItem.getUint().getName().equals("DMT")) {
			ResourceComponent resourcecomponentDMT = new ResourceComponent();
			resourcecomponentDMT.setContractresource(resourceItem);
			Item contractEvent = new Item();
			contractEvent.setId(ItemConstants.ITEM_CONTRACT);
			ContractShipmentEvent contractShipEvent = contractShipmentEventService
					.findByContractAndEventId(resourceItem.getContract(), contractEvent);
			PriceIndex WMT = priceComponentService.findById(ItemConstants.PRICE_INDEX_WMT);
			PriceIndex DMT = priceComponentService.findById(ItemConstants.PRICE_INDEX_DMT);
			resourcecomponentDMT.setEvent(contractShipEvent);
			resourcecomponentDMT.setPriceComponent(DMT);
			BigDecimal DMTValue = resourceItem.getQuantity();
			resourcecomponentDMT.setValue(DMTValue);
			resourcecomponentDMT
					.setMaxValue(DMTValue.multiply(new BigDecimal("100").add(resourceItem.getTolerancePlus()))
							.divide(new BigDecimal("100"), 3, RoundingMode.HALF_UP));
			resourcecomponentDMT
					.setMinValue(DMTValue.multiply(new BigDecimal("100").subtract(resourceItem.getToleranceMinus()))
							.divide(new BigDecimal("100"), 3, RoundingMode.HALF_UP));
			resourcecomponentDMT.setComponentValueStage("Contract Value");
			resourceComponentService.save(resourcecomponentDMT);

			BigDecimal WMTValue = DMTValue.multiply(new BigDecimal("100"))
					.divide((new BigDecimal("100").subtract(waterValue)), 3, RoundingMode.HALF_UP);
			ResourceComponent resourcecomponentWMT = new ResourceComponent();
			resourcecomponentWMT.setContractresource(resourceItem);
			resourcecomponentWMT.setEvent(contractShipEvent);
			resourcecomponentWMT.setPriceComponent(WMT);
			resourcecomponentWMT.setValue(WMTValue);
			resourcecomponentWMT.setComponentValueStage("Contract Value");
			resourcecomponentWMT
					.setMaxValue(WMTValue.multiply(new BigDecimal("100").add(resourceItem.getTolerancePlus()))
							.divide(new BigDecimal("100"), 3, RoundingMode.HALF_UP));
			resourcecomponentWMT
					.setMinValue(WMTValue.multiply(new BigDecimal("100").subtract(resourceItem.getToleranceMinus()))
							.divide(new BigDecimal("100"), 3, RoundingMode.HALF_UP));
			resourceComponentService.save(resourcecomponentWMT);

		} else {
			ResourceComponent resourcecomponentDMT = new ResourceComponent();
			resourcecomponentDMT.setContractresource(resourceItem);
			Item contractEvent = new Item();
			contractEvent.setId(ItemConstants.ITEM_CONTRACT);
			ContractShipmentEvent contractShipEvent = contractShipmentEventService
					.findByContractAndEventId(resourceItem.getContract(), contractEvent);
			PriceIndex WMT = priceComponentService.findById(ItemConstants.PRICE_INDEX_WMT);
			PriceIndex DMT = priceComponentService.findById(ItemConstants.PRICE_INDEX_DMT);
			resourcecomponentDMT.setEvent(contractShipEvent);
			resourcecomponentDMT.setPriceComponent(DMT);
			BigDecimal WMTValue = resourceItem.getQuantity();
			BigDecimal DMTValue = WMTValue.multiply(new BigDecimal("100").subtract(waterValue))
					.divide(new BigDecimal("100"), 3, RoundingMode.HALF_UP);
			resourcecomponentDMT.setValue(DMTValue);
			resourcecomponentDMT.setComponentValueStage("Contract Value");
			resourcecomponentDMT
					.setMaxValue(DMTValue.multiply(new BigDecimal("100").add(resourceItem.getTolerancePlus()))
							.divide(new BigDecimal("100"), 3, RoundingMode.HALF_UP));
			resourcecomponentDMT
					.setMinValue(DMTValue.multiply(new BigDecimal("100").subtract(resourceItem.getToleranceMinus()))
							.divide(new BigDecimal("100"), 3, RoundingMode.HALF_UP));
			resourceComponentService.save(resourcecomponentDMT);

			ResourceComponent resourcecomponentWMT = new ResourceComponent();
			resourcecomponentWMT.setContractresource(resourceItem);
			resourcecomponentWMT.setEvent(contractShipEvent);
			resourcecomponentWMT.setPriceComponent(WMT);
			resourcecomponentWMT.setValue(WMTValue);
			resourcecomponentWMT.setComponentValueStage("Contract Value");
			resourcecomponentWMT
					.setMaxValue(WMTValue.multiply(new BigDecimal("100").add(resourceItem.getTolerancePlus()))
							.divide(new BigDecimal("100"), 3, RoundingMode.HALF_UP));
			resourcecomponentWMT
					.setMinValue(WMTValue.multiply(new BigDecimal("100").subtract(resourceItem.getToleranceMinus()))
							.divide(new BigDecimal("100"), 3, RoundingMode.HALF_UP));
			resourceComponentService.save(resourcecomponentWMT);
		}

		// 克隆首款价、尾款价、
		List<ContractResourcePrice> contractResourcePriceList = contractresourcePriceService
				.findByContractRresource(resourceItem);
		for (ContractResourcePrice contractResourcePrice : contractResourcePriceList) {
			// 需要先查詢 ResourcePriceQp
			List<ResourcePriceQp> resourcePriceQpList = resourcePriceQPService
					.findByContractResourcePrice(contractResourcePrice);

			contractResourcePrice.setId(null);
			contractResourcePrice.setContractResource(contractresource);
			contractresourcePriceService.save(contractResourcePrice);

			// 克隆priceQP、
			for (ResourcePriceQp resourcePriceQp : resourcePriceQpList) {
				resourcePriceQp.setId(null);
				resourcePriceQp.setContractResourcePrice(contractResourcePrice);
				resourcePriceQPService.save(resourcePriceQp);
			}

		}
		// 克隆后刷新页面
		refreshCommodity();
	}

	public void refreshCommodity() {
		buildResourceInfo();
	}

	// 资源删除前判断
	private boolean deleteResourceBefore(Contractresource resourceItemDebf) {
		// 资源删除前先判断该资源是否为出口，若为出口，可以删除，若是进口，先判断该资源是否已被使用，在删除
		if (resourceItemDebf.getContract().getRoleId().getName().equals("Sell")) {
			return true;
		} else if (resourceItemDebf.getContract().getRoleId().getName().equals("Buy")) {
			BigDecimal useAmount = contractresourceService.findCounterPartyAmnout(resourceItemDebf);
			if (useAmount != null) {
				NotificationUtil.show("This Resouce has been allocated, Cannot be delete!");
				return false;
			} else {
				return true;
			}
		}
		return true;
	}

	public void deleteContractResource(Contractresource resourceItem) {

		if (!deleteResourceBefore(resourceItem))
			return;


		contractresourceService.delete(resourceItem);
		//
		if (resourceItem.getCounterpartyResource() != null) {
			BigDecimal CTuseAmount = contractresourceService
					.findCounterPartyAmnout(resourceItem.getCounterpartyResource());
			if (CTuseAmount != null) {
				resourceItem.getCounterpartyResource()
						.setBalQty(resourceItem.getCounterpartyResource().getQuantity().subtract(CTuseAmount));
			} else {
				resourceItem.getCounterpartyResource().setBalQty(resourceItem.getCounterpartyResource().getQuantity());
			}
			contractresourceService.save(resourceItem.getCounterpartyResource());
		}

		buildResourceInfo();
	}

	public void deleteContractResourcee(Contractresource resourceItem) {
		resourcePriceQPService.deleteByContractresource(resourceItem);
		resourceComponentService.deleteByContractresource(resourceItem);
		contractresourcePriceService.deleteByContractResource(resourceItem);
		contractresourceService.delete(resourceItem);
		updateCounterPartyResource(resourceItem);
		refreshCommodity();
	}

	private void updateCounterPartyResource(Contractresource resourceItem) {
		if (resourceItem.getCounterpartyResource() != null) {
			BigDecimal CTuseAmount = contractresourceService
					.findCounterPartyAmnout(resourceItem.getCounterpartyResource());
			if (CTuseAmount != null) {
				resourceItem.getCounterpartyResource()
						.setBalQty(resourceItem.getCounterpartyResource().getQuantity().subtract(CTuseAmount));
			} else {
				resourceItem.getCounterpartyResource().setBalQty(resourceItem.getCounterpartyResource().getQuantity());
			}
			contractresourceService.save(resourceItem.getCounterpartyResource());
		}
	}

	public Contract getContract() {
		return contract;
	}

	public void setContract(Contract contract) {
		this.contract = contract;
	}

	public AddCommodityWindow getAddShipPartyWindow() {
		return addShipPartyWindow;
	}

	public void setAddShipPartyWindow(AddCommodityWindow addShipPartyWindow) {
		this.addShipPartyWindow = addShipPartyWindow;
	}

	private User getCurrentUser() {
		return (User) VaadinSession.getCurrent().getAttribute(User.class.getName());
	}

	public Boolean checkResource(Contract contract) {
		Boolean cheResource = true;
		List<Contractresource> contractresourceList = contractresourceService.findByContract(contract);
		if (contractresourceList.size() < 1) {
			return cheResource = true;
		} else {

			for (Contractresource contractresource : contractresourceList) {
				if (contractresource.getCommodityId() == null) {
					NotificationUtil.error("Commodity of the resource  number " + contractresource.getResourceRef()
							+ " can not be null");
					return cheResource = false;
				}
				if (contractresource.getQuantity() == null || contractresource.getQuantity().equals("")) {
					NotificationUtil.error("Quantity of the resource  number " + contractresource.getResourceRef()
							+ " can not be null");
					return cheResource = false;
				}
				if (contractresource.getUint() == null) {
					NotificationUtil.error(
							"Unit of the resource  number " + contractresource.getResourceRef() + " can not be null");
					return cheResource = false;
				}
				if (contractresource.getCurrency() == null) {
					NotificationUtil.error("Currency of the resource  number " + contractresource.getResourceRef()
							+ " can not be null");
					return cheResource = false;
				}
				if (contractresource.getLoadPort() == null) {
					NotificationUtil.error("Load Port of the resource  number " + contractresource.getResourceRef()
							+ "  can not be null");
					return cheResource = false;
				}
				if (contractresource.getDischargingPort() == null) {
					NotificationUtil.error("Discharging Port  of the resource  number "
							+ contractresource.getResourceRef() + " can not be null");
					return cheResource = false;
				}
				if (contractresource.getSettlement() == null) {

					NotificationUtil.error("Settlement of the resource  number " + contractresource.getResourceRef()
							+ " can not be null");
					return cheResource = false;
				}
			}
		}
		return cheResource;

	}

	private String getAmend(String txt, String amendTxt) {
		if (amendTxt != null && !amendTxt.equals("") && !amendTxt.equals(txt)) {
			return "<span class=\"erp-txt-lineth\">" + amendTxt + "</span>" + "<span class=\"erp-txt-red\">"+txt+ "</span>";
		} else if(amendContract!=null && (amendTxt == null || amendTxt.equals(""))){
			return "<span class=\"erp-txt-red\">"+txt+ "</span>";
		}else if(txt!=null){
			return txt;
		}else{
			return "";
		}
	}

	public Boolean checkPrice() {
		List<Contractresource> resources = contractresourceService.findByContract(contract);
		if (resources.size() == 0) {
			NotificationUtil.error("The Contract has no resources.");
			return false;
		}

		Item priceType = new Item();
		priceType.setId(ItemConstants.ITEM_FINAL_PRICE);
		for (Contractresource resource : resources) {
			// 查询资源的尾款价格
			List<ContractResourcePrice> finalList = contractresourcePriceService
					.findByContractResourceAndPriceType(resource, priceType);

			String caption = getResourceCaption(resource);
			if (ObjectUtils.isEmpty(finalList)) {
				NotificationUtil.error("Please fill in " + caption + " Final Price.");
				return false;
			}

			if (!checkPriceDetail(finalList)) {
				NotificationUtil.error(caption + " Final Price is not complete, please fill in the complete.");
				return false;
			}
		}
		return true;
	}

	private String getResourceCaption(Contractresource resource) {
		Contract contract = resource.getContract();
		boolean isSell = contract.getRoleId().getId().equals(ItemConstants.ITEM_ROLE_SELLER);
		String caption = "";
		

		
		// Panel的标题
		if (isSell) {
			if (resource.getCounterpartyResource() != null) {
				
				String resourceRef = resource.getCounterpartyResource().getResourceRef();
				if(resourceRef.endsWith("02")||resourceRef.endsWith("03")||resourceRef.endsWith("04")) {
					resourceRef = resourceRef.substring(0,resourceRef.length()-2);
				}
				
				caption = "Ref:" + resourceRef+" "+resource.getShipName();
			}else {
				
				String resourceRef = resource.getResourceRef();
				if(resourceRef.endsWith("02")||resourceRef.endsWith("03")||resourceRef.endsWith("04")) {
					resourceRef = resourceRef.substring(0,resourceRef.length()-2);
				}
				
				caption = "Ref:" + resourceRef+" "+resource.getShipName();
			}
		} else {
			
			String resourceRef = resource.getResourceRef();
			if(resourceRef.endsWith("02")||resourceRef.endsWith("03")||resourceRef.endsWith("04")) {
				resourceRef = resourceRef.substring(0,resourceRef.length()-2);
			}
			caption = "Ref:" + resource.getResourceRef()+" "+resource.getShipName();
		}
		return caption;
	}

	private boolean checkPriceDetail(List<ContractResourcePrice> priceList) {
		if (ObjectUtils.isEmpty(priceList)) {
			return false;
		}

		for (ContractResourcePrice price : priceList) {
			List<ResourcePriceQp> priceQpList = price.getResourcePriceQps();

			if (StringUtils.isTrimEmpty(price.getComponentDetail()))
				return false;

			// 判断是否含有PriceIndex
			boolean hasNo = hasNoPriceIndex(price.getComponentDetail());
			if (ObjectUtils.isEmpty(priceQpList) && !hasNo)
				return false;

			for (ResourcePriceQp qp : priceQpList) {
				if (qp.getPrecisionValue().intValue() <= 0)
					return false;

				if (qp.getPeriodTypeId() == null)
					return false;
			}
		}

		return true;
	}

	private boolean hasNoPriceIndex(String componentDetail) {
		StringTokenizer st = new StringTokenizer(componentDetail, "(,)+-*/");
		while (st.hasMoreElements()) {
			String element = st.nextToken().trim();
			if (!element.equals("Round") && !element.equals("Max")) {
				Pattern pattern = Pattern.compile("^(-?\\d+)(\\.\\d+)?");
				if (!pattern.matcher(element).matches()) {
					PriceIndex component = priceComponentService.findByComponentCode(element);
					if (component != null && component.getComponentType().getId() == ItemConstants.ITEM_Market_Index) {
						return false;
					}
				}
			}
		}
		return true;
	}

}
