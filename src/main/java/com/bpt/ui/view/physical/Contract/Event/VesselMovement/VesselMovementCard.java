package com.bpt.ui.view.physical.Contract.Event.VesselMovement;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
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

import com.bpt.entity.Contract;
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
import com.bpt.service.ContractresourceService;
import com.bpt.service.FileTemplateService;
import com.bpt.service.FtpService;
import com.bpt.service.ItemService;
import com.bpt.service.PortService;
import com.bpt.ui.component.ConfirmButton;
import com.bpt.ui.component.ERPPanel;
import com.bpt.ui.component.ErpComboBox;
import com.bpt.ui.component.FilePreviewWindow;
import com.bpt.ui.view.physical.Contract.ContractDetail;
import com.bpt.ui.view.physical.Contract.Event.ResourceInfoCard;
import com.bpt.ui.view.physical.Contract.Event.template.DownloaderCertFile;
import com.bpt.ui.view.physical.Contract.MainDetail.template.ContractExcelTemplate;
import com.bpt.ui.view.physical.Contract.MainDetail.template.ContractTemplate;
import com.bpt.ui.view.physical.Contract.MainDetail.template.ContractWordTemplate;
import com.bpt.util.FileUtil;
import com.bpt.util.FtpFileReceiver;
import com.bpt.util.NotificationUtil;
import com.bpt.util.ObjectUtils;
import com.bpt.util.downloader.WaterRemarkContract;
import com.constant.ItemConstants;
import com.constant.ItemEnum;
import com.constant.StringConstants;
import com.vaadin.v7.data.util.BeanItemContainer;
import com.vaadin.server.FileDownloader;
import com.vaadin.server.FontAwesome;
import com.vaadin.server.StreamResource;
import com.vaadin.server.VaadinSession;
import com.vaadin.server.StreamResource.StreamSource;
import com.vaadin.v7.ui.AbstractSelect.ItemCaptionMode;
import com.vaadin.ui.Button;
import com.vaadin.v7.ui.ComboBox;
import com.vaadin.ui.CustomComponent;
import com.vaadin.v7.ui.DateField;
import com.vaadin.ui.GridLayout;
import com.vaadin.v7.ui.HorizontalLayout;
import com.vaadin.v7.ui.Label;
import com.vaadin.v7.ui.Table;
import com.vaadin.v7.ui.Table.ColumnGenerator;
import com.vaadin.v7.ui.TextField;
import com.vaadin.ui.UI;
import com.vaadin.v7.ui.Upload;
import com.vaadin.v7.ui.Upload.SucceededEvent;
import com.vaadin.v7.ui.Upload.SucceededListener;
import com.vaadin.v7.ui.VerticalLayout;

@SuppressWarnings("serial")
@Component
@Scope("prototype")
public class VesselMovementCard extends CustomComponent {

	private ShipCard shipCard;
	private ResourceInfoCard resoruceInfoCard;

	private DateField movementTimeValue;
	private ComboBox movementTypeValue;
	private ErpComboBox portValue;
	private BeanItemContainer<Item> movementTypeContainer;
	private BeanItemContainer<Port> portContainer;
	private ERPPanel panel;
	private Boolean submitFail;

	private ContractShipmentEvent contractShipmentEvent;
	private Contractresource resource;
	private Ship ship;

	@Autowired
	private PortService portService;
	@Autowired
	private ItemService itemService;
	@Autowired
	private ContractShipmentEventService contractShipmentEventService;
	@Autowired
	private BLResourceMappingService blResourceMappingService;
	@Autowired
	private ContractresourceService contractresourceService;
	@Autowired
	private FileTemplateService fileTemplateService;
	@Autowired
	private ApplicationContext context;
	@Autowired
	private ContractEventFileService contractEventFileService;
	@Autowired
	private FtpService ftpService;
	// 上传
	private Upload upload;
	// 接收器
	private FtpFileReceiver receiver;
	//
	private Set<ContractEventFile> contractEventFileList = new HashSet<ContractEventFile>();
	private BeanItemContainer<FileTemplate> fileTemplateContainer;
	private BeanItemContainer<ContractEventFile> contractEventFileContainer;
	private Button createFileBtn;
	private ComboBox fileTemplateComboBox;

	private final Logger logger = LoggerFactory.getLogger(VesselMovementCard.class);

	public VesselMovementCard() {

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
		resoruceInfoCard = new ResourceInfoCard(context);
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
		else {
			Item item = (Item) movementTypeValue.getValue();
			contractShipmentEvent.setSubeventType(item);
			if (contractShipmentEvent.getDetail() == null) {
				contractShipmentEvent.setDetail(item.getName());
			} else {
				StringBuffer buf = new StringBuffer(contractShipmentEvent.getDetail());
				buf.append("/" + item.getName());
				contractShipmentEvent.setDetail(buf.toString());
			}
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
				downloaderCertFile(template);
				return;
			} else if (filename.equals("Cert_Of_Origin.xlsx")) {
				downloaderCertFile(template);
				return;
			} else if (filename.equals("Cert_Of_Weight.xlsx")) {
				downloaderCertFile(template);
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

			try {
				ftpService.storeFile("EventFile", newFilename, inputStream);
				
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
			} catch (Exception e1) {
				NotificationUtil.error(e1.getMessage());
			}
			
		});
	}

	private void downloaderCertFile(FileTemplate template) {
		DownloaderCertFile downloaderCertFile = context.getBean(DownloaderCertFile.class);

		contractEventFileList.addAll(downloaderCertFile.downloaderCertFile(resource, template));

		contractEventFileContainer.removeAllItems();
		contractEventFileContainer.addAll(contractEventFileList);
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
		
		movementTimeValue.setValue(contractShipmentEvent.getEventTime());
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

		portValue = new ErpComboBox();
		portContainer = new BeanItemContainer<Port>(Port.class);
		portValue.addStyleName("erp-form-control");
		portValue.setContainerDataSource(portContainer);
		portValue.setImmediate(true);
		portValue.setNewItemsAllowed(true);
		portValue.addStyleName("erp-form-control");
		mainInfo.addComponent(portValue, 1, 1);

		// Movement Time
		Label movementTimeLabel = new Label(StringConstants.Movement_Time);
		movementTimeLabel.addStyleName("erp-form-label");
		mainInfo.addComponent(movementTimeLabel, 0, 2);

		movementTimeValue = new DateField();
		movementTimeValue.setResolution(DateField.RESOLUTION_MIN);
		movementTimeValue.setDateFormat("yyyy-MM-dd HH:mm");
		movementTimeValue.addStyleName("erp-form-control");
		mainInfo.addComponent(movementTimeValue, 1, 2);
		
		movementTypeValue.addValueChangeListener(e -> {
			setCardByShip();
		});
		portValue.addValueChangeListener(e -> {
			setCardByShip();
		});
		movementTimeValue.addValueChangeListener(e -> {
			setCardByShip();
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

				ConfirmButton deleteBtn = new ConfirmButton(FontAwesome.TRASH_O, StringConstants.CONFIRM_DELETE);
				deleteBtn.addClickListener(e -> {
					try {
						ftpService.deleteFile("EventFile", contractEventFile.getFileLocation());
						
						// 删除
						if (contractEventFile.getId() != null) {
							contractEventFileService.delete(contractEventFile);
						}

						contractEventFileList.remove(contractEventFile);
						contractEventFileContainer.removeAllItems();
						contractEventFileContainer.addAll(contractEventFileList);
					} catch (Exception e1) {
						NotificationUtil.error(e1.getMessage());
					}
					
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
		
		Contract contract = resource == null ? null : resource.getContract();
		if (contract == null) {
			contract = contractShipmentEvent.getContract();
		}
		
		if (contract != null && ship != null && resource != null) {
			List<Contractresource> resourceList = contractresourceService.findByContract(contract);
			if (resourceList.size() <= 1) {
				return;
			}
			
			VesselMovementView view = (VesselMovementView) UI.getCurrent().getNavigator().getCurrentView();
			List<VesselMovementCard> cards = view.getCards();
			
			if (cards.size() == resourceList.size()) {
				return;
			}
			
			Map<Integer, Contractresource> resourceMap = new HashMap<>();
			
			Item vesselNomination = ItemEnum.getInstance().CONTRACT_EVENT_NOMINATION.getItem();
			List<ContractShipmentEvent> vesselNominationList = contractShipmentEventService
					.findByContractAndEventIdOrderByEventTime(contract, vesselNomination);
			
			for (ContractShipmentEvent shipmentEvent : vesselNominationList) {
				if (shipmentEvent.getVessel() != null 
						&& shipmentEvent.getVessel().getId().intValue() == ship.getId().intValue()
						&& shipmentEvent.getContractresource() != null 
						&& shipmentEvent.getContractresource().getId().intValue() != resource.getId().intValue()) {
					resourceMap.put(shipmentEvent.getContractresource().getId(), shipmentEvent.getContractresource());
				}
			}
			
			if (!ObjectUtils.isEmpty(resourceMap)) {
				Item vesselMovement = ItemEnum.getInstance().CONTRACT_EVENT_MOVEMENT.getItem();
				
				resourceMap.forEach((id, resource) -> {
					List<ContractShipmentEvent> vesselMovementList = contractShipmentEventService
							.findByContractresourceAndEventId(resource, vesselMovement);
					
					if (!ObjectUtils.isEmpty(vesselMovementList)) {
						ContractShipmentEvent vesselMovementEvent = vesselMovementList.get(vesselMovementList.size() - 1);
						
						contractShipmentEvent.setId(null);
						contractShipmentEvent.setContractresource(resource);
						contractShipmentEventService.save(contractShipmentEvent, contractEventFileList);
					}
				});
			}
		}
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
			if (template.getPath().startsWith("Cert")) {
				FileTemplate orginal = new FileTemplate();
				templateList.add(orginal);

				orginal.setId(template.getId());
				orginal.setName(WaterRemarkContract.OrginalWaterRemark + " " + template.getName());
				orginal.setPath(template.getPath());

				FileTemplate copy = new FileTemplate();
				templateList.add(copy);

				copy.setId(template.getId() + 10000);
				copy.setName(WaterRemarkContract.CopyWaterRemark + " " + template.getName());
				copy.setPath(template.getPath());
			} else {
				templateList.add(template);
			}
		}

		fileTemplateContainer.addAll(templateList);

	}

	// 判断Movement Type的类型，Load 开头保存在 port_of_loading，Discharge 名字开头保存在
	// port_of_unloading
	private Boolean judgeMovementType() {
		Item eventType = (Item) movementTypeValue.getValue();
		return eventType.getName().startsWith("Load");
	}

	private User getCurrentUser() {
		return (User) VaadinSession.getCurrent().getAttribute(User.class.getName());
	}

	public Contractresource getResource() {
		return resource;
	}

	public Ship getShip() {
		return ship;
	}
	
	public DateField getMovementTimeValue() {
		return movementTimeValue;
	}

	public ComboBox getMovementTypeValue() {
		return movementTypeValue;
	}

	public ErpComboBox getPortValue() {
		return portValue;
	}

	private void setCardByShip() {
		if (resource == null) {
			return;
		}
		
		VesselMovementView view = (VesselMovementView) UI.getCurrent().getNavigator().getCurrentView();
		
		List<VesselMovementCard> cards = view.getCards();
		if (cards.size() == 1) {
			return;
		}
		
		for (VesselMovementCard card : cards) {
			if (((card.getShip() != null && card.getShip().getId().intValue() == ship.getId().intValue())
					||(card.getShip()==null && ship == null))
					&& card.getResource() != null && card.getResource().getId().intValue() != resource.getId().intValue()) {
				card.getMovementTypeValue().select(movementTypeValue.getValue());
				card.getPortValue().select(portValue.getValue());
				card.getMovementTimeValue().setValue(movementTimeValue.getValue());
			}
		}
	}
}
