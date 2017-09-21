package com.bpt.ui.view.physical.Contract.Event.Laytime;

import java.io.ByteArrayInputStream;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import javax.annotation.PostConstruct;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;
import org.springframework.util.ObjectUtils;

import com.bpt.configure.FtpHelper;
import com.bpt.configure.FtpSource;
import com.bpt.entity.BLResourceMapping;
import com.bpt.entity.ContractCost;
import com.bpt.entity.ContractEventFile;
import com.bpt.entity.ContractShipmentEvent;
import com.bpt.entity.Contractresource;
import com.bpt.entity.DisportDeclaration;
import com.bpt.entity.FileTemplate;
import com.bpt.entity.Item;
import com.bpt.entity.Ship;
import com.bpt.entity.User;
import com.bpt.service.BLResourceMappingService;
import com.bpt.service.ContractCostService;
import com.bpt.service.ContractEventFileService;
import com.bpt.service.ContractShipmentEventService;
import com.bpt.service.DisportDeclarationService;
import com.bpt.service.FileTemplateService;
import com.bpt.ui.component.ConfirmButton;
import com.bpt.ui.component.ERPPanel;
import com.bpt.ui.view.physical.Contract.Event.ResourceInfoCard;
import com.bpt.ui.view.physical.Contract.Event.template.CertOfAnalysis;
import com.bpt.ui.view.physical.Contract.Event.template.CertOfOrigin;
import com.bpt.ui.view.physical.Contract.Event.template.CertOfWeight;
import com.bpt.ui.view.physical.Contract.MainDetail.template.ContractExcelTemplate;
import com.bpt.ui.view.physical.Contract.MainDetail.template.ContractTemplate;
import com.bpt.ui.view.physical.Contract.MainDetail.template.ContractWordTemplate;
import com.bpt.ui.view.physical.Contract.loi.template.ExcelTemplate;
import com.bpt.util.FileUtil;
import com.bpt.util.FtpFileReceiver;
import com.bpt.util.NotificationUtil;
import com.bpt.util.downloader.WaterRemarkContract;
import com.constant.ItemConstants;
import com.constant.ItemEnum;
import com.constant.StringConstants;
import com.vaadin.data.Validator.InvalidValueException;
import com.vaadin.data.util.BeanItemContainer;
import com.vaadin.data.validator.RegexpValidator;
import com.vaadin.server.FileDownloader;
import com.vaadin.server.FontAwesome;
import com.vaadin.server.StreamResource;
import com.vaadin.server.VaadinSession;
import com.vaadin.shared.ui.datefield.Resolution;
import com.vaadin.ui.AbstractSelect.ItemCaptionMode;
import com.vaadin.ui.Alignment;
import com.vaadin.ui.Button;
import com.vaadin.ui.ComboBox;
import com.vaadin.ui.CustomComponent;
import com.vaadin.ui.DateField;
import com.vaadin.ui.GridLayout;
import com.vaadin.ui.HorizontalLayout;
import com.vaadin.ui.Label;
import com.vaadin.ui.Table;
import com.vaadin.ui.Table.ColumnGenerator;
import com.vaadin.ui.TextField;
import com.vaadin.ui.Upload;
import com.vaadin.ui.Upload.SucceededEvent;
import com.vaadin.ui.Upload.SucceededListener;
import com.vaadin.ui.VerticalLayout;

@SuppressWarnings("serial")
@Component
@Scope("prototype")
public class LayTimeCard extends CustomComponent {

	private ShipCard shipCard;
	private ResourceInfoCard resoruceInfoCard;

	private Label eventTypeLabel;
	private Label portValue;
	private ERPPanel panel;
	private Boolean submitFail;

	private DateField disportStartLabel;
	private DateField disportEndLabel;
	private DateField disportNorLabel;
	private TextField disportRateLabel;
	private TextField costLabel;
	private Label layTimeAllowed;
	private Label layTime;
	private ComboBox costType;
	private Label demurrageLabel;
	private Label turnTimeLabel;

	private Ship ship;

	private ContractShipmentEvent contractShipmentEvent;
	private Contractresource resource;
	
	@Autowired
	private ContractShipmentEventService contractShipmentEventService;
	@Autowired
	private BLResourceMappingService blResourceMappingService;
	@Autowired
	private FileTemplateService fileTemplateService;
	@Autowired
	private ApplicationContext context;
	@Autowired
	private ContractEventFileService contractEventFileService;
	@Autowired
	private DisportDeclarationService disportDeclarationService;
	@Autowired
	private ContractCostService contractCostService;
	// 上传
	private Upload upload;
	// 接收器
	private FtpFileReceiver receiver;
	//
	private FtpHelper ftpHelper;
	private Set<ContractEventFile> contractEventFileList = new HashSet<ContractEventFile>();
	private BeanItemContainer<FileTemplate> fileTemplateContainer;
	private BeanItemContainer<ContractEventFile> contractEventFileContainer;
	private Button createFileBtn;
	private ComboBox fileTemplateComboBox;
	private final Logger logger = LoggerFactory.getLogger(LayTimeCard.class);

	public LayTimeCard() {

	}

	@PostConstruct
	private void init() {
		initUI();
		initEvent();
		initData();
	}

	private void initUI() {

		// 自定义容器
		panel = new ERPPanel();
		setCompositionRoot(panel);

		// 资源常规信息
		resoruceInfoCard = new ResourceInfoCard();
		panel.addBodyContent(resoruceInfoCard);

		// 船信息
		shipCard = new ShipCard();
		panel.addBodyContent(shipCard);

		// 输入信息
		HorizontalLayout mainLayout = buildMainLayout();
		panel.addBodyContent(mainLayout);
	}

	private ContractShipmentEvent getContractShipmentEvent() {
		if (disportRateLabel.getValue() != null && !disportRateLabel.getValue().equals("")) {
			contractShipmentEvent.setDischargeRate(new BigDecimal(disportRateLabel.getValue()));
		} else {
			contractShipmentEvent.setDischargeRate(null);
		}
		contractShipmentEvent.setDischargeStart(disportStartLabel.getValue());
		contractShipmentEvent.setDischargeEnd(disportEndLabel.getValue());

		return contractShipmentEvent;
	}

	private void initEvent() {
		upload.addSucceededListener(new SucceededListener() {
			@Override
			public void uploadSucceeded(SucceededEvent event) {
				// create object
				ContractEventFile contractEventFile = new ContractEventFile();
				contractEventFile.setFileName(receiver.getOldName());
				contractEventFile.setFileLocation(receiver.getNewName());
				contractEventFile.setEventLinkType("Contract");
				if (contractShipmentEvent.getContract() != null) {
					contractEventFile.setEventLinkId(contractShipmentEvent.getContract().getId());
				}
				contractEventFile.setUploadTime(new Date());
				contractEventFile.setUpLoadUser(getCurrentUser());
				if (!contractEventFile.getFileName().equals("") && contractEventFile.getFileName() != null) {

					ftpHelper.storeFile(receiver.getNewName(),
							new ByteArrayInputStream(receiver.getFos().toByteArray()));
					contractEventFileList.add(contractEventFile);
					contractEventFileContainer.removeAllItems();
					contractEventFileContainer.addAll(contractEventFileList);
					logger.debug(contractEventFile.getFileName() + "上传成功！更名为:->" + contractEventFile.getFileLocation());
				} else {
					NotificationUtil.error("Please select the correct file upload ");
				}

			}
		});

		createFileBtn.addClickListener(e -> {
			FileTemplate template = (FileTemplate) fileTemplateComboBox.getValue();
			if (template == null) {
				NotificationUtil.error("Plase select a file template to create a file");
				return;
			}
			// 生成模版文件

			// 获取模版文件名称
			String filename = template.getPath();

			// 合同模版
			ContractTemplate contractTemplate = null;
			if (filename.equals("Contract.docx")) {
				contractTemplate = context.getBean(ContractWordTemplate.class);
			} else if (filename.equals("Contract.xlsx")) {
				contractTemplate = context.getBean(ContractExcelTemplate.class);
			} else if (filename.equals("Cert_Of_Analysis.xlsx")) {
				downCertFile(template);
				return;
			} else if (filename.equals("Cert_Of_Origin.xlsx")) {
				downCertFile(template);
				return;
			} else if (filename.equals("Cert_Of_Weight.xlsx")) {
				downCertFile(template);
				return;
			} else {
				NotificationUtil.error("Template not found!");
				return;
			}

			// 根据合同数据以及模板文件，进行初始化
			contractTemplate.initData(contractShipmentEvent.getContract(), filename);
			// 生成处理后的数据
			ByteArrayInputStream inputStream = (ByteArrayInputStream) contractTemplate.getStream();
			// 生成新文件名，保存到FTP中的文件名
			String newFilename = UUID.randomUUID().toString() + "." + FileUtil.getExtensionName(filename);

			ftpHelper.storeFile(newFilename, inputStream);

			ContractEventFile contractEventFile = new ContractEventFile();
			contractEventFile.setFileLocation(newFilename);
			contractEventFile.setFileDescription("模版生成文件");
			String contractId = "";
			if (contractShipmentEvent.getContract() != null) {
				contractId = contractShipmentEvent.getContract().getContractId() + "_";

				contractEventFile.setEventLinkId(contractShipmentEvent.getContract().getId());
			}
			contractEventFile.setFileName(contractId + newFilename);
			contractEventFile.setEventLinkType("Contract");
			contractEventFile.setUploadTime(new Date());
			contractEventFile.setUpLoadUser(getCurrentUser());

			contractEventFileList.add(contractEventFile);

			contractEventFileContainer.removeAllItems();
			contractEventFileContainer.addAll(contractEventFileList);
		});
	}
	
	private void downCertFile(FileTemplate template) {
		// 获取模版文件名称
		String filename = template.getPath();

		// 模版
		CertOfAnalysis certOfAnalysis = null;
		CertOfOrigin certOfOrigin = null;
		CertOfWeight certOfWeight = null;

		if (filename.equals("Cert_Of_Analysis.xlsx")) {
			certOfAnalysis = context.getBean(CertOfAnalysis.class);
		} else if (filename.equals("Cert_Of_Origin.xlsx")) {
			certOfOrigin = context.getBean(CertOfOrigin.class);
		} else if (filename.equals("Cert_Of_Weight.xlsx")) {
			certOfWeight = context.getBean(CertOfWeight.class);
		} else {
			NotificationUtil.error("Template not found!");
			return;
		}

		List<BLResourceMapping> list = blResourceMappingService.findByContractResource(resource);
		if (ObjectUtils.isEmpty(list)) {
			NotificationUtil.error("The Invoice has not any one bill of lading.");
			return;
		}

		// 设置船信息
		Item eventType = ItemEnum.getInstance().CONTRACT_EVENT_NOMINATION.getItem();

		ExcelTemplate excelTemplate = context.getBean(ExcelTemplate.class);

		for (BLResourceMapping blResourceMapping : list) {
			Ship ship = null;

			List<ContractShipmentEvent> events = contractShipmentEventService
					.findByContractresourceAndEventId(resource, eventType);
			for (ContractShipmentEvent event : events) {
				if (event.getVessel() != null) {
					ship = event.getVessel();
					break;
				}
			}

			Map<String, Object> map = new HashMap<String, Object>();

			if (filename.equals("Cert_Of_Analysis.xlsx")) {
				map = certOfAnalysis.getConfig(blResourceMapping.getBl(), resource, ship);
			} else if (filename.equals("Cert_Of_Origin.xlsx")) {
				map = certOfOrigin.getConfig(blResourceMapping.getBl(), resource, ship);
			} else if (filename.equals("Cert_Of_Weight.xlsx")) {
				map = certOfWeight.getConfig(blResourceMapping.getBl(), resource, ship);
			}

			// 根据合同数据以及模板文件，进行初始化
			String name = template.getName();
			if (name != null && name.startsWith(WaterRemarkContract.CopyWaterRemark))
				excelTemplate.initData(map, filename, WaterRemarkContract.CopyWaterRemark);
			else 
				excelTemplate.initData(map, filename);
			// 生成处理后的数据
			ByteArrayInputStream inputStream = (ByteArrayInputStream) excelTemplate.getStream();
			// 生成新文件名，保存到FTP中的文件名
			String newFilename = UUID.randomUUID().toString() + "." + FileUtil.getExtensionName(filename);
			// FTP文件处理器
			FtpHelper ftpHelper = context.getBean(FtpHelper.class, "/ERP/EventFile/");
			ftpHelper.storeFile(newFilename, inputStream);

			ContractEventFile contractEventFile = new ContractEventFile();
			contractEventFile.setFileName("BL_" + blResourceMapping.getBl().getBlRef() + "_" + filename);
			contractEventFile.setFileLocation(newFilename);
			contractEventFile.setFileDescription("模版生成文件" + filename);
			contractEventFile.setEventLinkType("Invoice");
			contractEventFile.setUpLoadUser(getCurrentUser());
			contractEventFile.setUploadTime(new Date());
			
			contractEventFileList.add(contractEventFile);
			
			contractEventFileContainer.removeAllItems();
			contractEventFileContainer.addAll(contractEventFileList);
		}
	}

	// 初始化数据
	public void init(ContractShipmentEvent contractShipmentEvent, int index) {
		this.contractShipmentEvent = contractShipmentEvent;
		// 设置标题
		panel.setHeader("Resource:" + index);

		// 设置资源信息
		resource = contractShipmentEvent.getContractresource();
		resoruceInfoCard.init(resource);

		// 设置船信息
		Item vesselNomination = new Item();
		vesselNomination.setId(ItemConstants.ITEM_VESSEL_NOMINATION);
		List<ContractShipmentEvent> contractShipmentEventList = contractShipmentEventService
				.findByContractresourceAndEventId(resource, vesselNomination);
		ship = null;
		for (ContractShipmentEvent contractShipmentEventt : contractShipmentEventList) {
			if (contractShipmentEventt.getVessel() != null) {
				ship = contractShipmentEventt.getVessel();
				break;
			}
		}
		shipCard.init(ship);

		// 设置附件信息
		// 初始化附件
		contractEventFileList.clear();
		if (contractShipmentEvent.getContractEventFileList() != null)
			contractEventFileList.addAll(contractShipmentEvent.getContractEventFileList());
		contractEventFileContainer.removeAllItems();
		contractEventFileContainer.addAll(contractEventFileList);

		eventTypeLabel.setValue(contractShipmentEvent.getEventId().getName());
		portValue.setValue(contractShipmentEvent.getUnloadingPort().getName());
		demurrageLabel.setValue(contractShipmentEvent.getContractresource().getDemurrageRate());
		turnTimeLabel.setValue(contractShipmentEvent.getContractresource().getTurntime());

	}

	private GridLayout buildInfoLayout() {
		GridLayout mainInfo = new GridLayout(4, 6);
		mainInfo.addStyleName("erp-form");
		mainInfo.setWidth("100%");
		mainInfo.setSpacing(true);

		// Movement Type
		Label eventType = new Label(StringConstants.Event_Type);
		eventType.addStyleName("erp-control-label");
		mainInfo.addComponent(eventType, 0, 0);
		mainInfo.setComponentAlignment(eventType, Alignment.MIDDLE_CENTER);
		eventTypeLabel = new Label();
		eventTypeLabel.addStyleName("erp-form-label");
		mainInfo.addComponent(eventTypeLabel, 1, 0);

		// port
		Label portLabel = new Label(StringConstants.PORT_NAME);
		portLabel.addStyleName("erp-form-label");
		mainInfo.addComponent(portLabel, 2, 0);

		portValue = new Label();
		portValue.addStyleName("erp-form-label");
		mainInfo.addComponent(portValue, 3, 0);

		Label disportNor = new Label(StringConstants.Dischange_Port_NOR);
		disportNor.addStyleName("erp-control-label");
		mainInfo.addComponent(disportNor, 0, 1);
		mainInfo.setComponentAlignment(disportNor, Alignment.MIDDLE_CENTER);
		disportNorLabel = new DateField();
		disportNorLabel.setRequired(true);
		disportNorLabel.addStyleName("erp-form-label");
		mainInfo.addComponent(disportNorLabel, 1, 1);

		Label disportRate = new Label(StringConstants.Dischange_Rate);
		disportRate.addStyleName("erp-control-label");
		mainInfo.addComponent(disportRate, 2, 1);
		mainInfo.setComponentAlignment(disportRate, Alignment.MIDDLE_CENTER);
		disportRateLabel = new TextField();
		disportRateLabel.addStyleName("erp-form-control");
		mainInfo.addComponent(disportRateLabel, 3, 1);
		disportRateLabel.setRequired(true);
		disportRateLabel.addValidator(new RegexpValidator("^\\d{1,10}(.\\d{0,3})?$",
				"Disport Rate is a BigDecimal and has 1-3 decimal places."));
		disportRateLabel.addValueChangeListener(e -> {
			try {
				disportRateLabel.validate();
				List<DisportDeclaration> ddList;
				if (contractShipmentEvent.getContract().getRoleId().getId() == ItemConstants.ITEM_ROLE_SELLER) {
					ddList = disportDeclarationService.findByResourceAndPortName(
							contractShipmentEvent.getContractresource(),
							contractShipmentEvent.getUnloadingPort().getName());
				} else {
					ddList = disportDeclarationService.findByResourceCounterpartyResourceAndPortName(
							contractShipmentEvent.getContractresource(),
							contractShipmentEvent.getUnloadingPort().getName());

				}
				if (ddList.size() > 0) {
					BigDecimal totalAmount = new BigDecimal(0);
					for (DisportDeclaration dd : ddList) {
						totalAmount = totalAmount.add(dd.getQuantity());
					}
					layTimeAllowed.setValue(totalAmount
							.divide(new BigDecimal(disportRateLabel.getValue()), 2, BigDecimal.ROUND_UP).toString());
				}
			} catch (InvalidValueException invalidValueException) {
				NotificationUtil.show(invalidValueException.getMessage());
				disportRateLabel.setValidationVisible(true);
			}
		});

		Label turnTime = new Label(StringConstants.Turntime);
		turnTime.addStyleName("erp-control-label");
		mainInfo.addComponent(turnTime, 0, 2);
		mainInfo.setComponentAlignment(turnTime, Alignment.MIDDLE_CENTER);
		turnTimeLabel = new Label();
		turnTimeLabel.addStyleName("erp-form-label");
		mainInfo.addComponent(turnTimeLabel, 1, 2);

		Label demurrage = new Label(StringConstants.Demurrage_Rate);
		demurrage.addStyleName("erp-form-label");
		mainInfo.addComponent(demurrage, 2, 2);

		demurrageLabel = new Label();
		demurrageLabel.addStyleName("erp-form-label");
		mainInfo.addComponent(demurrageLabel, 3, 2);

		Label disportStart = new Label(StringConstants.LayTime_Start);
		disportStart.addStyleName("erp-form-label");
		mainInfo.addComponent(disportStart, 0, 3);
		mainInfo.setComponentAlignment(disportStart, Alignment.MIDDLE_CENTER);
		disportStartLabel = new DateField();
		disportStartLabel.setRequired(true);
		disportStartLabel.setResolution(Resolution.MINUTE);
		disportStartLabel.addStyleName("erp-form-control");
		mainInfo.addComponent(disportStartLabel, 1, 3);

		disportStartLabel.addValueChangeListener(e -> {
			if (disportStartLabel.getValue() != null && disportEndLabel.getValue() != null) {
				if (disportStartLabel.getValue().before(disportEndLabel.getValue())) {
					BigDecimal DateDiff = new BigDecimal(
							disportEndLabel.getValue().getTime() - disportStartLabel.getValue().getTime());
					DateDiff = DateDiff.divide(new BigDecimal(24.0 * 60 * 60 * 1000), 2, BigDecimal.ROUND_UP);
					layTime.setValue(DateDiff.toString());
				} else {
					NotificationUtil.show("Discharge Commenced Time Must Early Than Discharge Completed Time.");
				}
			}
		});

		Label dischargeEnd = new Label(StringConstants.LayTime_End);
		dischargeEnd.addStyleName("erp-control-label");
		mainInfo.addComponent(dischargeEnd, 2, 3);
		mainInfo.setComponentAlignment(dischargeEnd, Alignment.MIDDLE_CENTER);
		disportEndLabel = new DateField();
		disportEndLabel.setRequired(true);
		disportEndLabel.setResolution(Resolution.MINUTE);
		disportEndLabel.addStyleName("erp-form-control");
		mainInfo.addComponent(disportEndLabel, 3, 3);

		disportEndLabel.addValueChangeListener(e -> {
			if (disportStartLabel.getValue() != null && disportEndLabel.getValue() != null) {
				if (disportStartLabel.getValue().before(disportEndLabel.getValue())) {
					BigDecimal DateDiff = new BigDecimal(
							disportEndLabel.getValue().getTime() - disportStartLabel.getValue().getTime());
					DateDiff = DateDiff.divide(new BigDecimal(24.0 * 60 * 60 * 1000), 2, BigDecimal.ROUND_UP);
					layTime.setValue(DateDiff.toString());
				} else {
					NotificationUtil.show("Discharge Commenced Time Must Early Than Discharge Completed Time.");
				}
			}
		});

		Label layTimeAllowedLabel = new Label(StringConstants.LayTime_Allowed);
		layTimeAllowedLabel.addStyleName("erp-form-label");
		mainInfo.addComponent(layTimeAllowedLabel, 0, 4);

		layTimeAllowed = new Label();
		layTimeAllowed.addStyleName("erp-form-label");
		mainInfo.addComponent(layTimeAllowed, 1, 4);

		Label layTimeLabel = new Label(StringConstants.LayTime);
		layTimeLabel.addStyleName("erp-form-label");
		mainInfo.addComponent(layTimeLabel, 2, 4);

		layTime = new Label();
		layTime.addStyleName("erp-form-label");
		mainInfo.addComponent(layTime, 3, 4);

		Label costTypeLabel = new Label(StringConstants.CostType);
		costTypeLabel.addStyleName("erp-form-label");
		mainInfo.addComponent(costTypeLabel, 0, 5);

		costType = new ComboBox();
		costType.addStyleName("erp-form-control");
		costType.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		costType.setItemCaptionPropertyId("name");
		BeanItemContainer<Item> costValueContainer = new BeanItemContainer<Item>(Item.class);
		costType.setContainerDataSource(costValueContainer);
		costValueContainer.addItem(ItemEnum.getInstance().OTHER_COST_TYPE_DEMURRAGE.getItem());
		costValueContainer.addItem(ItemEnum.getInstance().OTHER_COST_TYPE_DESPATCH.getItem());
		mainInfo.addComponent(costType, 1, 5);

		Label cost = new Label(StringConstants.Cost);
		cost.addStyleName("erp-control-label");
		mainInfo.addComponent(cost, 2, 5);
		mainInfo.setComponentAlignment(cost, Alignment.MIDDLE_CENTER);
		costLabel = new TextField();
		costLabel.addStyleName("erp-form-control");
		mainInfo.addComponent(costLabel, 3, 5);
		costLabel.addValidator(
				new RegexpValidator("^\\d{1,10}(.\\d{0,2})?$", "Cost is a BigDecimal and has 1-2 decimal places."));
		costLabel.addValueChangeListener(e -> {
			try {
				costLabel.validate();
			} catch (InvalidValueException invalidValueException) {
				NotificationUtil.show(invalidValueException.getMessage());
				costLabel.setValidationVisible(true);
			}
		});

		return mainInfo;
	}

	private VerticalLayout buildFileLayout() {

		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.setSpacing(true);

		// 标题
		Label caption = new Label(StringConstants.Attachment_upload);
		mainLayout.addComponent(caption);

		// 上传附件
		// 接收器
		receiver = new FtpFileReceiver();
		// 上传器
		upload = new Upload(null, receiver);
		upload.addStyleName("erp-primary");
		mainLayout.addComponent(upload);

		// 生成模版功能
		HorizontalLayout createTemplateLayout = buildCreateTemplate();
		mainLayout.addComponent(createTemplateLayout);

		// 附件表格功能
		Table table = buildTable();
		mainLayout.addComponent(table);

		return mainLayout;
	}

	private HorizontalLayout buildCreateTemplate() {

		// 自动生成模版文件到附件中
		HorizontalLayout fileTemplateLayout = new HorizontalLayout();
		fileTemplateLayout.setWidth("100%");

		// 选择文件模版
		fileTemplateComboBox = new ComboBox();
		fileTemplateComboBox.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		fileTemplateComboBox.setItemCaptionPropertyId("name");
		fileTemplateContainer = new BeanItemContainer<>(FileTemplate.class);
		fileTemplateComboBox.setContainerDataSource(fileTemplateContainer);
		fileTemplateLayout.addComponent(fileTemplateComboBox);

		// 生成模版文件
		createFileBtn = new Button(StringConstants.Create_Template_File);
		createFileBtn.addStyleName("erp-btn erp-primary");
		fileTemplateLayout.addComponent(createFileBtn);

		return fileTemplateLayout;
	}

	// 显示附件表格
	private Table buildTable() {

		Table table = new Table();
		table.addStyleName("erp-table erp-table-striped");
		table.setPageLength(3);
		table.setWidth("100%");
		table.setColumnHeader("fileName", StringConstants.FILE_NAME);
		table.setColumnHeader("fileDescription", StringConstants.File_Description);
		table.setColumnHeader("action", StringConstants.ACTION);

		contractEventFileContainer = new BeanItemContainer<ContractEventFile>(ContractEventFile.class);
		table.setContainerDataSource(contractEventFileContainer);

		// 附件 描述
		table.addGeneratedColumn("fileDescription", new ColumnGenerator() {

			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				ContractEventFile contractEventFile = (ContractEventFile) itemId;
				TextField descriptiontxt = new TextField();
				descriptiontxt.setValue(contractEventFile.getFileDescription());
				descriptiontxt.addValueChangeListener(e -> {
					contractEventFile.setFileDescription(descriptiontxt.getValue());

				});
				return descriptiontxt;
			}
		});

		// 操作
		table.addGeneratedColumn("action", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				ContractEventFile contractEventFile = (ContractEventFile) itemId;
				HorizontalLayout operationLayout = new HorizontalLayout();
				// Download Button
				Button downloadButton = new Button(FontAwesome.DOWNLOAD);

				// 为组件绑定下载事件
				String oldname = contractEventFile.getFileName();
				String newName = contractEventFile.getFileLocation();
				FileDownloader fileDownloader = new FileDownloader(
						new StreamResource(context.getBean(FtpSource.class, newName), oldname));
				fileDownloader.extend(downloadButton);

				// Delete Button
				ConfirmButton deleteBtn = new ConfirmButton(FontAwesome.TRASH_O, StringConstants.CONFIRM_DELETE);
				deleteBtn.addClickListener(e -> {
					// 删除
					if (contractEventFile.getId() != null) {
						contractEventFileService.delete(contractEventFile);
					}

					// Delete this file from FTP
					ftpHelper.deleteFile(contractEventFile.getFileLocation());

					contractEventFileList.remove(contractEventFile);
					contractEventFileContainer.removeAllItems();
					contractEventFileContainer.addAll(contractEventFileList);
				});
				operationLayout.addComponents(downloadButton, deleteBtn);
				return operationLayout;
			}
		});

		table.setVisibleColumns("fileName", "fileDescription", "action");
		return table;
	}

	// 输入信息，包括基本字段以及附件
	private HorizontalLayout buildMainLayout() {

		// 水平布局
		HorizontalLayout mainLayout = new HorizontalLayout();
		mainLayout.setWidth("100%");

		// 左侧录入信息
		GridLayout infoLayout = buildInfoLayout();
		mainLayout.addComponent(infoLayout);

		// 右侧附件信息
		VerticalLayout fileLayout = buildFileLayout();
		mainLayout.addComponent(fileLayout);

		return mainLayout;
	}

	public void submit() {

		ContractShipmentEvent contractShipmentEvent = getContractShipmentEvent();
		contractShipmentEvent.setVessel(ship);
		contractShipmentEventService.save(contractShipmentEvent, contractEventFileList);

		ContractShipmentEvent contractShipmentNorEvent = new ContractShipmentEvent();
		contractShipmentNorEvent.setContract(contractShipmentEvent.getContract());
		contractShipmentNorEvent.setContractresource(contractShipmentEvent.getContractresource());
		contractShipmentNorEvent.setUnloadingPort(contractShipmentEvent.getUnloadingPort());
		contractShipmentNorEvent.setCreateBy(contractShipmentEvent.getCreateBy());
		contractShipmentNorEvent.setEventTime(disportNorLabel.getValue());
		contractShipmentNorEvent.setVessel(ship);
		contractShipmentNorEvent.setEventName(ItemEnum.getInstance().CONTRACT_EVENT_DISCHARGE_NOR.getName());
		contractShipmentNorEvent.setEventId(ItemEnum.getInstance().CONTRACT_EVENT_MOVEMENT.getItem());
		contractShipmentNorEvent.setSubeventType(ItemEnum.getInstance().CONTRACT_EVENT_DISCHARGE_NOR.getItem());

		contractShipmentEventService.save(contractShipmentNorEvent);

		if (costType.getValue() != null && !costLabel.isEmpty()) {

			ContractCost cost = new ContractCost();
			cost.setContract(contractShipmentEvent.getContract());
			cost.setContractresource(contractShipmentEvent.getContractresource());
			cost.setCostType((Item) costType.getValue());
			cost.setCreateBy(contractShipmentEvent.getCreateBy());
			cost.setCreateTime(new Date());
			cost.setAmount(new BigDecimal(costLabel.getValue()));
			cost.setStatus(ItemEnum.getInstance().COST_STATUS_DRAFT.getItem());
			cost.setCostStage(ItemEnum.getInstance().CONTRACT_COST_STAGE_OTHER.getItem());
			cost.setDate(disportNorLabel.getValue());
			cost.setDetail("Port " + contractShipmentEvent.getUnloadingPort().getName() + " "
					+ contractShipmentEvent.getEventId().getName() + " " + cost.getCostType().getName() + " cost.");
			cost.setCurrency(ItemEnum.getInstance().CURRENCY_USD.getItem());
			if (contractShipmentEvent.getContract().getRoleId().getId() == ItemConstants.ITEM_ROLE_BUYER) {

				cost.setPaymentRole(ItemEnum.getInstance().PAYMENT_ROLE_AP.getItem());
			} else {
				cost.setPaymentRole(ItemEnum.getInstance().PAYMENT_ROLE_AR.getItem());
			}
			contractCostService.save(cost);
		}

	}

	public boolean getFail() {
		if (disportStartLabel.getValue() != null && disportEndLabel.getValue() != null) {
			if (!disportStartLabel.getValue().before(disportEndLabel.getValue())) {
				NotificationUtil.show("Discharge Commenced Time Must Early Than Discharge Completed Time.");
				return true;
			}
		} else {
			NotificationUtil.show("Discharge Commenced Time And Discharge Completed Time Cannot Be Null.");
			return true;
		}

		if (disportNorLabel.getValue() == null) {
			NotificationUtil.show("Discharge Nor Date Cannot Be Null.");
			return true;
		}

		if (disportRateLabel.getValue() == null) {
			NotificationUtil.show("Discharge Rate Cannot Be Null.");
			return true;
		}

		if ((costType.getValue() == null && !costLabel.isEmpty())
				|| (costType.getValue() != null && costLabel.isEmpty())) {
			NotificationUtil.show("If one of the CostType and Cost is not null, then they can not are Null.");
			return true;
		}

		submitFail = false;// true为有空值，不能保存

		return submitFail;
	}

	private void initData() {
		// 初始化合同模版
		List<FileTemplate> templateList = new ArrayList<>();
		
		List<FileTemplate> fileTemplateList = fileTemplateService.findAll();
		for (FileTemplate template : fileTemplateList) {
			templateList.add(template);
			
			if (template.getPath().startsWith("Cert")) {
				template.setName(WaterRemarkContract.OrginalWaterRemark + " " + template.getName());
				
				
				FileTemplate tmp = new FileTemplate();
				templateList.add(tmp);
				
				tmp.setName(WaterRemarkContract.CopyWaterRemark + " " + template.getName());
				tmp.setPath(template.getPath());
			}
		}
		
		fileTemplateContainer.addAll(templateList);

		// FTP文件处理器
		ftpHelper = context.getBean(FtpHelper.class, "/ERP/EventFile/");
	}

	private User getCurrentUser() {
		return (User) VaadinSession.getCurrent().getAttribute(User.class.getName());
	}

}
