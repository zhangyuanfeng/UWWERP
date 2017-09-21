package com.bpt.ui.view.physical.Contract.Event.VesselMovement;

import java.io.ByteArrayInputStream;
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
import com.bpt.entity.ContractEventFile;
import com.bpt.entity.ContractShipmentEvent;
import com.bpt.entity.Contractresource;
import com.bpt.entity.FileTemplate;
import com.bpt.entity.Item;
import com.bpt.entity.ItemGroup;
import com.bpt.entity.Port;
import com.bpt.entity.Ship;
import com.bpt.entity.User;
import com.bpt.service.BLResourceMappingService;
import com.bpt.service.ContractEventFileService;
import com.bpt.service.ContractShipmentEventService;
import com.bpt.service.FileTemplateService;
import com.bpt.service.ItemService;
import com.bpt.service.PortService;
import com.bpt.ui.component.ConfirmButton;
import com.bpt.ui.component.ERPPanel;
import com.bpt.ui.view.manage.ship.ship.create.ShipSubmitAfter;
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
import com.vaadin.data.util.BeanItemContainer;
import com.vaadin.server.FileDownloader;
import com.vaadin.server.FontAwesome;
import com.vaadin.server.StreamResource;
import com.vaadin.server.VaadinSession;
import com.vaadin.ui.AbstractSelect.ItemCaptionMode;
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
public class EditVesselMoveMentCard  extends CustomComponent implements ShipSubmitAfter{
	private ShipCard shipCard;
	private ResourceInfoCard resoruceInfoCard;

	private DateField movementTimeValue;
	private ComboBox movementTypeValue;
	private ComboBox portValue;
	private BeanItemContainer<Item> movementTypeContainer;
	private BeanItemContainer<Port> portContainer;
	private ERPPanel panel;
	private Boolean submitFail;

	private ContractShipmentEvent contractShipmentEvent;
	private Contractresource resource;
	
	@Autowired
	private PortService portService;
	@Autowired
	private ItemService itemService;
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
	
	private final Logger logger = LoggerFactory.getLogger(EditVesselMoveMentCard.class);

	public EditVesselMoveMentCard() {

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

		// Movement Type
		if (movementTypeValue.getValue() == null || movementTypeValue.getValue().equals(""))
			contractShipmentEvent.setSubeventType(null);
		else{
			Item item=(Item) movementTypeValue.getValue();
			contractShipmentEvent.setSubeventType(item);
			contractShipmentEvent.setDetail(item.getName());
		}
		// port
		if (portValue.getValue() == null || portValue.getValue().equals(""))
			contractShipmentEvent.setInsuredAmount(null);
		else {
			if (judgeMovementType())
				contractShipmentEvent.setLoadingPort((Port) portValue.getValue());
			else
				contractShipmentEvent.setUnloadingPort((Port) portValue.getValue());
		}

		// Movement Time
		if (movementTimeValue.getValue() != null)
			contractShipmentEvent.setEventTime(movementTimeValue.getValue());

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
					logger.debug(
							contractEventFile.getFileName() + "上传成功！更名为:->" + contractEventFile.getFileLocation());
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
	public void init(ContractShipmentEvent contractShipmentEvent) {
		this.contractShipmentEvent = contractShipmentEvent;

		// 设置资源信息
		resource = contractShipmentEvent.getContractresource();
		resoruceInfoCard.init(resource);

		// 设置船信息
		Item vesselNomination = new Item();
		vesselNomination.setId(ItemConstants.ITEM_VESSEL_NOMINATION);
		List<ContractShipmentEvent> contractShipmentEventList = contractShipmentEventService
				.findByContractresourceAndEventId(resource, vesselNomination);
		Ship shipp = null;
		for (ContractShipmentEvent contractShipmentEventt : contractShipmentEventList) {
			if (contractShipmentEventt.getVessel() != null) {
				shipp = contractShipmentEventt.getVessel();
				break;
			}
		}
		shipCard.init(shipp);
		
		movementTypeValue.setValue(contractShipmentEvent.getSubeventType());
	   
		if(contractShipmentEvent.getSubeventType()!=null){
		   if(contractShipmentEvent.getSubeventType().getName().startsWith("Load")){
			  portValue.setValue(contractShipmentEvent.getLoadingPort());
		   }else
			  portValue.setValue(contractShipmentEvent.getUnloadingPort());
		}
		movementTimeValue.setValue(contractShipmentEvent.getEventTime());

		// 设置附件信息
		// 初始化附件
		contractEventFileList.clear();
		if (contractShipmentEvent.getContractEventFileList() != null)
			contractEventFileList.addAll(contractShipmentEvent.getContractEventFileList());
		contractEventFileContainer.removeAllItems();
		contractEventFileContainer.addAll(contractEventFileList);
	}

	private GridLayout buildInfoLayout() {
		GridLayout mainInfo = new GridLayout(2, 5);
		mainInfo.addStyleName("erp-form");
		mainInfo.setWidth("100%");
		mainInfo.setSpacing(true);

		// Movement Type
		Label movementTypeLabel = new Label(StringConstants.Movement_Type);
		movementTypeLabel.addStyleName("erp-form-label");
		mainInfo.addComponent(movementTypeLabel, 0, 0);

		movementTypeValue = new ComboBox();
		movementTypeContainer = new BeanItemContainer<Item>(Item.class);
		movementTypeValue.addStyleName("erp-form-control");
		movementTypeValue.setContainerDataSource(movementTypeContainer);
		movementTypeValue.setImmediate(true);
		movementTypeValue.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		movementTypeValue.setNewItemsAllowed(true);
		movementTypeValue.setItemCaptionPropertyId("name");
		movementTypeValue.addStyleName("erp-form-control");
		mainInfo.addComponent(movementTypeValue, 1, 0);

		// ****************************** Line 2 *****************************
		// port
		Label portLabel = new Label(StringConstants.PORT_NAME);
		portLabel.addStyleName("erp-form-label");
		mainInfo.addComponent(portLabel, 0, 1);

		portValue = new ComboBox();
		portContainer = new BeanItemContainer<Port>(Port.class);
		portValue.addStyleName("erp-form-control");
		portValue.setContainerDataSource(portContainer);
		portValue.setImmediate(true);
		portValue.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		portValue.setNewItemsAllowed(true);
		portValue.setItemCaptionPropertyId("name");
		portValue.addStyleName("erp-form-control");
		mainInfo.addComponent(portValue, 1, 1);

		// Movement Time
		Label movementTimeLabel = new Label(StringConstants.Movement_Time);
		movementTimeLabel.addStyleName("erp-form-label");
		mainInfo.addComponent(movementTimeLabel, 0, 2);

		movementTimeValue = new DateField();
		movementTimeValue.addStyleName("erp-form-control");
		mainInfo.addComponent(movementTimeValue, 1, 2);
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
		contractShipmentEventService.save(contractShipmentEvent, contractEventFileList);
	}

	public boolean getFail() {
		submitFail = false;// true为有空值，不能保存
		if (movementTypeValue.getValue() == null || movementTypeValue.getValue().equals("")) {
			NotificationUtil.error(StringConstants.MOVEMENT_TYPE_CAN_NOT_BE_NULL);
			return submitFail = true;
		}
		if (portValue.getValue() == null || portValue.getValue().equals("")) {
			NotificationUtil.error(StringConstants.PORT_CAN_NOT_BE_NULL);
			return submitFail = true;
		}
		return submitFail;
	}

	private void initData() {
		// 初始Port
		List<Port> ports = portService.findAll();
		portContainer.addAll(ports);

		// 初始化Movement Type
		ItemGroup movementTypeGroup = new ItemGroup();
		movementTypeGroup.setId(ItemConstants.Movement_Type);
		List<Item> movementTypeList = itemService.findByItemGroup(movementTypeGroup);
		movementTypeContainer.addAll(movementTypeList);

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

	// 判断Movement Type的类型，Load 开头保存在 port_of_loading，Discharge 名字开头保存在
	// port_of_unloading
	private Boolean judgeMovementType() {
		Item eventType = (Item) movementTypeValue.getValue();
		return eventType.getName().startsWith("Load");
	}

	@Override
	public void sumbit(Ship ship) {
		// TODO Auto-generated method stub
		
	}

	private User getCurrentUser() {
		return (User) VaadinSession.getCurrent().getAttribute(User.class.getName());
	}
}
