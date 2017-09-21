package com.bpt.ui.view.physical.Contract.Event.disportDeclaration;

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
import com.bpt.entity.DisportDeclaration;
import com.bpt.entity.FileTemplate;
import com.bpt.entity.Item;
import com.bpt.entity.Ladingbill;
import com.bpt.entity.Port;
import com.bpt.entity.Ship;
import com.bpt.entity.User;
import com.bpt.service.BLDDMappingService;
import com.bpt.service.BLResourceMappingService;
import com.bpt.service.ContractEventFileService;
import com.bpt.service.ContractShipmentEventService;
import com.bpt.service.DisportDeclarationService;
import com.bpt.service.FileTemplateService;
import com.bpt.service.PortService;
import com.bpt.ui.component.ConfirmButton;
import com.bpt.ui.view.physical.Contract.ContractDetail;
import com.bpt.ui.view.physical.Contract.Event.ContractDetailEventView;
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
import com.vaadin.ui.Alignment;
import com.vaadin.ui.Button;
import com.vaadin.ui.ComboBox;
import com.vaadin.ui.HorizontalLayout;
import com.vaadin.ui.Label;
import com.vaadin.ui.Panel;
import com.vaadin.ui.Table;
import com.vaadin.ui.Table.ColumnGenerator;
import com.vaadin.ui.TextField;
import com.vaadin.ui.UI;
import com.vaadin.ui.Upload;
import com.vaadin.ui.Upload.SucceededEvent;
import com.vaadin.ui.Upload.SucceededListener;
import com.vaadin.ui.VerticalLayout;
import com.vaadin.ui.Window;

@SuppressWarnings("serial")
@Component
@Scope("prototype")
public class EditDisportDeclarationEvent extends Window implements DisportDeclarationEventRefresh {

	private EventInfoCard eventInfoCard;
	private ResourceInfoCard resoruceInfoCard;
	private VerticalLayout cardLayout;
	private Button submit;

	private List<DisportDeclarationCard> cards = new ArrayList<>();
	private Map<Integer, BigDecimal> countQtyBill = new HashMap<Integer, BigDecimal>();

	private DisportDeclaration disportDeclaration;
	private ContractShipmentEvent contractShipmentEvent;
	@Autowired
	private ContractShipmentEventService contractShipmentEventService;
	@Autowired
	private BLResourceMappingService blResourceMappingService;
	@Autowired
	private BLDDMappingService blDDMappingService;
	@Autowired
	private PortService portService;
	@Autowired
	private DisportDeclarationService disportDeclarationService;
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

	private Contractresource resource;

	public EditDisportDeclarationEvent(@Autowired ApplicationContext context) {
		this.context = context;

		contractShipmentEventService = context.getBean(ContractShipmentEventService.class);
		blResourceMappingService = context.getBean(BLResourceMappingService.class);
		blDDMappingService = context.getBean(BLDDMappingService.class);
		portService = context.getBean(PortService.class);
		disportDeclarationService = context.getBean(DisportDeclarationService.class);
		fileTemplateService = context.getBean(FileTemplateService.class);
		contractEventFileService = context.getBean(ContractEventFileService.class);

		initUI();
		initEvent();
		initData();

		cardLayout.removeAllComponents();
	}

	// 初始化数据
	public void init(ContractShipmentEvent contractShipmentEvent) {
		this.contractShipmentEvent = contractShipmentEvent;

		// 设置资源信息
		this.resource = contractShipmentEvent.getContractresource();

		// 设置船信息
		Item eventType = new Item();
		eventType.setId(ItemConstants.ITEM_VESSEL_NOMINATION);
		List<ContractShipmentEvent> events = contractShipmentEventService.findByContractresourceAndEventId(resource,
				eventType);
		Ship ship = null;
		for (ContractShipmentEvent event : events) {
			if (event.getVessel() != null) {
				ship = event.getVessel();
				break;
			}
		}

		disportDeclaration = new DisportDeclaration();
		disportDeclaration.setResource(resource);

		// 提单总量
		BigDecimal loadTotalQty = blResourceMappingService.getLoadTotalQty(resource);

		// 设置事件信息
		eventInfoCard.init(contractShipmentEvent);
		// 设置资源信息
		resoruceInfoCard.init(resource, loadTotalQty, ship);

		// 设置附件信息
		// 初始化附件
		contractEventFileList.clear();
		if (contractShipmentEvent.getContractEventFileList() != null)
			contractEventFileList.addAll(contractShipmentEvent.getContractEventFileList());
		contractEventFileContainer.removeAllItems();
		contractEventFileContainer.addAll(contractEventFileList);

		List<DisportDeclaration> disportDeclarationList = disportDeclarationService.findByResource(resource);
		if (ObjectUtils.isEmpty(disportDeclarationList)) {
			DisportDeclaration disportDeclaration = new DisportDeclaration();
			disportDeclaration.setResource(resource);

			DisportDeclarationCard card = context.getBean(DisportDeclarationCard.class);
			cardLayout.addComponent(card);
			cards.add(card);

			card.init(disportDeclaration, countQtyBill, EditDisportDeclarationEvent.this);
			refreshDisportDeclaration();
		} else {
			for (DisportDeclaration disportDeclaration : disportDeclarationList) {
				DisportDeclarationCard card = context.getBean(DisportDeclarationCard.class);
				cardLayout.addComponent(card);
				cards.add(card);

				card.init(disportDeclaration, countQtyBill, EditDisportDeclarationEvent.this);
				refreshDisportDeclaration();
				card.initEditDisportDeclaration();
			}
		}

		List<Ladingbill> ladingbillList = blResourceMappingService.findBLByResource(resource);
		if (!ObjectUtils.isEmpty(ladingbillList)) {
			for (Ladingbill lb : ladingbillList) {
				BigDecimal AssignedQty = blDDMappingService.getAssignedQty(lb);
				countQtyBill.put(lb.getId(), AssignedQty == null ? new BigDecimal("0") : AssignedQty);
			}
		}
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

	/*
	 * @PostConstruct private void init() { initUI(); initEvent(); initData();
	 * 
	 * cardLayout.removeAllComponents(); }
	 */
	private void initUI() {

		// 自定义容器
		Panel panel = new Panel();
		setContent(panel);
		setModal(true);

		VerticalLayout mainLayout = new VerticalLayout();
		panel.setContent(mainLayout);
		mainLayout.setWidth("100%");
		mainLayout.setSpacing(true);
		mainLayout.setMargin(true);

		// 输入信息
		HorizontalLayout infoLayout = buildMainLayout();
		mainLayout.addComponent(infoLayout);

		// 按钮
		VerticalLayout operateLayout = new VerticalLayout();
		mainLayout.addComponent(operateLayout);
		operateLayout.setWidth("100%");

		Button addDisportDeclaration = new Button(StringConstants.New_Disport_Declaration);
		operateLayout.addComponent(addDisportDeclaration);
		operateLayout.setComponentAlignment(addDisportDeclaration, Alignment.BOTTOM_RIGHT);
		addDisportDeclaration.addStyleName("erp-btn erp-primary");
		addDisportDeclaration.addClickListener(e -> {
			boolean Balance = false;
			// 判断是否未分配完Bill
			List<Ladingbill> ladingbillList = blResourceMappingService.findBLByResource(resource);
			if (!ObjectUtils.isEmpty(ladingbillList)) {
				for (Ladingbill lb : ladingbillList) {
					if (lb.getWeight() != null && countQtyBill.containsKey(lb.getId())) {
						BigDecimal qty = countQtyBill.get(lb.getId());
						if (lb.getWeight().compareTo(qty) != 0) {
							Balance = true;
							break;
						}
					}
				}
			}

			if (!Balance) {
				NotificationUtil.error("All Bill has been allocated.");
				return;
			}

			// 未分配完可以继续分配
			DisportDeclarationCard card = context.getBean(DisportDeclarationCard.class);
			cardLayout.addComponent(card);
			cards.add(card);

			DisportDeclaration disportDeclaration = new DisportDeclaration();
			disportDeclaration.setResource(resource);
			card.init(disportDeclaration, countQtyBill, EditDisportDeclarationEvent.this);
			refreshDisportDeclaration();
		});

		VerticalLayout layoutLayout = new VerticalLayout();
		mainLayout.addComponent(layoutLayout);
		layoutLayout.setWidth("100%");
		// 填方卡片的布局
		cardLayout = new VerticalLayout();
		layoutLayout.addComponent(cardLayout);
		layoutLayout.setExpandRatio(cardLayout, 1f);

		submit = new Button(StringConstants.SUBMIT);
		submit.addStyleName("erp-btn erp-primary");
		mainLayout.addComponent(submit);
		mainLayout.setComponentAlignment(submit, Alignment.MIDDLE_CENTER);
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
			}  else {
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

		submit.addClickListener(e -> {
			if (!checkSubmit()) {
				return;
			}

			for (DisportDeclarationCard card_c : cards) {
				if (!card_c.checkSubmit())
					return;
			}

			submit();
			submitAfter();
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
					deleteFile(contractEventFile);
				});
				operationLayout.addComponents(downloadButton, deleteBtn);
				return operationLayout;
			}
		});

		table.setVisibleColumns("fileName", "fileDescription", "action");
		return table;
	}

	// 删除按钮的点击事件
	public void deleteFile(ContractEventFile contractEventFile) {

		// 删除
		if (contractEventFile.getId() != null) {
			contractEventFileService.delete(contractEventFile);
		}
		// Delete this file from FTP
		ftpHelper.deleteFile(contractEventFile.getFileLocation());

		contractEventFileList.remove(contractEventFile);
		contractEventFileContainer.removeAllItems();
		contractEventFileContainer.addAll(contractEventFileList);

	}

	// 输入信息，包括基本字段以及附件
	private HorizontalLayout buildMainLayout() {

		// 水平布局
		HorizontalLayout mainLayout = new HorizontalLayout();
		mainLayout.setWidth("100%");

		// 左侧录入信息
		VerticalLayout leftLayout = new VerticalLayout();
		mainLayout.addComponent(leftLayout);
		leftLayout.setSpacing(true);
		leftLayout.setWidth("90%");

		eventInfoCard = new EventInfoCard();
		leftLayout.addComponent(eventInfoCard);
		eventInfoCard.setCaption(StringConstants.Event_Info);

		resoruceInfoCard = new ResourceInfoCard();
		leftLayout.addComponent(resoruceInfoCard);
		resoruceInfoCard.setCaption(StringConstants.ResourceLayout_Info);

		// 右侧附件信息
		VerticalLayout fileLayout = buildFileLayout();
		mainLayout.addComponent(fileLayout);

		return mainLayout;
	}

	public boolean checkSubmit() {
		if (ObjectUtils.isEmpty(cards)) {
			NotificationUtil.error(resource.getResourceRef() + " Resource have at least one Disport Declaration.");
			return false;
		}

		List<Ladingbill> ladingbillList = blResourceMappingService.findBLByResource(resource);
		if (!ObjectUtils.isEmpty(ladingbillList)) {
			for (Ladingbill lb : ladingbillList) {
				if (lb.getWeight() != null) {
					if (countQtyBill.containsKey(lb.getId())) {
						BigDecimal qty = countQtyBill.get(lb.getId());
						if (lb.getWeight().compareTo(qty) < 0) {
							NotificationUtil.error(lb.getBlRef() + " Bill excess allocation.");
							return false;
						} else if (lb.getWeight().compareTo(qty) > 0) {
							NotificationUtil.error(lb.getBlRef() + " Bill is not fully allocated.");
							return false;
						}
					} else {
						NotificationUtil.error(lb.getBlRef() + " Bill is not fully allocated.");
						return false;
					}
				}

			}
		}

		Set<Integer> ddIds = new HashSet<>();
		for (DisportDeclarationCard card : cards) {
			ComboBox DisportDeclarationValue = card.getDisportDeclarationValue();

			if (DisportDeclarationValue.getValue() == null) {
				continue;
			}

			Port port = (Port) DisportDeclarationValue.getValue();
			if (ddIds.contains(port.getId())) {
				NotificationUtil.error(port.getName() + " repeat selection, please choose another one.");
				return false;
			} else {
				ddIds.add(port.getId());
			}
		}

		return true;
	}

	public void submit() {
		if (ObjectUtils.isEmpty(cards)) {
			NotificationUtil.error(resource.getResourceRef() + " Resource have at least one Disport Declaration.");
			return;
		}

		contractShipmentEventService.save(contractShipmentEvent, contractEventFileList);

		// 保存
		for (DisportDeclarationCard card : cards) {
			card.submit();
		}

		NotificationUtil.success("Sumbit success!");
	}

	@Override
	public void refreshCards(DisportDeclarationCard card) {
		cards.remove(card);
		cardLayout.removeComponent(card);
		refreshDisportDeclaration();
	}

	@Override
	public void refreshCountQtyBill(Map<Integer, BigDecimal> alterQtyBill) {
		// countQtyBill.clear();
		countQtyBill.putAll(alterQtyBill);
	}

	@Override
	public void refreshDisportDeclaration() {
		List<Port> unselected = portService.findAll();

		// 移除已选港口
		for (DisportDeclarationCard card : cards) {
			ComboBox DisportDeclarationValue = card.getDisportDeclarationValue();

			if (DisportDeclarationValue.getValue() != null) {
				unselected.remove((Port) DisportDeclarationValue.getValue());
			}
		}

		for (DisportDeclarationCard card : cards) {
			ComboBox DisportDeclarationValue = card.getDisportDeclarationValue();

			List<Port> dds = new ArrayList<Port>();
			dds.addAll(unselected);
			if (DisportDeclarationValue.getValue() != null) {
				dds.add(0, (Port) DisportDeclarationValue.getValue());
			}

			BeanItemContainer<Port> disportDeclarationContainer = card.getDisportDeclarationContainer();
			disportDeclarationContainer.removeAllItems();
			disportDeclarationContainer.addAll(dds);
		}
	}

	public List<DisportDeclarationCard> getCards() {
		return cards;
	}

	public void setCards(List<DisportDeclarationCard> cards) {
		this.cards = cards;
	}

	public Map<Integer, BigDecimal> getCountQtyBill() {
		return countQtyBill;
	}

	public void setCountQtyBill(Map<Integer, BigDecimal> countQtyBill) {
		this.countQtyBill = countQtyBill;
	}

	public void submitAfter() {
		close();
		UI.getCurrent().getNavigator().navigateTo(ContractDetail.CONTRACT_DETAIL);
		ContractDetail view = (ContractDetail) UI.getCurrent().getNavigator().getCurrentView();
		ContractDetailEventView eventView = view.getContractDetailEventView();
		view.setSelectedTab(eventView);
		view.refresh();

	}

	private User getCurrentUser() {
		return (User) VaadinSession.getCurrent().getAttribute(User.class.getName());
	}
}
