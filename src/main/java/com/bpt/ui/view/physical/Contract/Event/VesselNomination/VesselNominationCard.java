package com.bpt.ui.view.physical.Contract.Event.VesselNomination;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.math.BigDecimal;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import javax.annotation.PostConstruct;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import com.bpt.entity.Company;
import com.bpt.entity.ContractEventFile;
import com.bpt.entity.ContractShipmentEvent;
import com.bpt.entity.Contractresource;
import com.bpt.entity.FileTemplate;
import com.bpt.entity.Item;
import com.bpt.entity.ItemGroup;
import com.bpt.entity.PreInsurance;
import com.bpt.entity.Ship;
import com.bpt.entity.User;
import com.bpt.service.BLResourceMappingService;
import com.bpt.service.CompanyService;
import com.bpt.service.ContractEventFileService;
import com.bpt.service.ContractShipmentEventService;
import com.bpt.service.ContractresourceService;
import com.bpt.service.FileTemplateService;
import com.bpt.service.FtpService;
import com.bpt.service.ItemGroupService;
import com.bpt.service.ItemService;
import com.bpt.service.PreInsuranceService;
import com.bpt.service.ShipService;
import com.bpt.ui.component.ConfirmButton;
import com.bpt.ui.component.ERPPanel;
import com.bpt.ui.component.ErpComboBox;
import com.bpt.ui.component.FilePreviewWindow;
import com.bpt.ui.view.manage.ship.ship.create.CreateShipWindow;
import com.bpt.ui.view.manage.ship.ship.create.ShipSubmitAfter;
import com.bpt.ui.view.physical.Contract.Event.ResourceInfoCard;
import com.bpt.ui.view.physical.Contract.Event.template.DownloaderCertFile;
import com.bpt.ui.view.physical.Contract.MainDetail.template.ContractExcelTemplate;
import com.bpt.ui.view.physical.Contract.MainDetail.template.ContractTemplate;
import com.bpt.ui.view.physical.Contract.MainDetail.template.ContractWordTemplate;
import com.bpt.util.FileUtil;
import com.bpt.util.FtpFileReceiver;
import com.bpt.util.NotificationUtil;
import com.bpt.util.NumberUtils;
import com.bpt.util.downloader.WaterRemarkContract;
import com.constant.ItemConstants;
import com.constant.ItemEnum;
import com.constant.StringConstants;
import com.vaadin.v7.data.Validator.InvalidValueException;
import com.vaadin.v7.data.util.BeanItemContainer;
import com.vaadin.v7.data.validator.RegexpValidator;
import com.vaadin.server.FileDownloader;
import com.vaadin.server.FontAwesome;
import com.vaadin.server.StreamResource;
import com.vaadin.server.VaadinSession;
import com.vaadin.server.StreamResource.StreamSource;
import com.vaadin.v7.ui.AbstractSelect.ItemCaptionMode;
import com.vaadin.ui.Button;
import com.vaadin.v7.ui.ComboBox;
import com.vaadin.ui.CustomComponent;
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
import com.vaadin.ui.Window;
import com.vaadin.ui.Window.CloseEvent;
import com.vaadin.ui.Window.CloseListener;

@SuppressWarnings("serial")
@Component
@Scope("prototype")
public class VesselNominationCard extends CustomComponent implements ShipSubmitAfter {

	private ShipInfoCard shipInfoCard;
	private ResourceInfoCard resoruceInfoCard;
	private ComboBox shipValue;
	private ComboBox insuranceCoverValue;
	private ErpComboBox brokerValue;
	private BeanItemContainer<Company> brokerContainer;
	
	private TextField demurrageRateValue;
	private TextField insuredAmountValue;
	private TextField uponOBLValue;
	private BeanItemContainer<Ship> shipContainer;
	private BeanItemContainer<Item> insuranceCoverContainer;
	private Label needLOA;
	private ERPPanel panel;
	private Button addShip;
	private Button copyBtn;

	private ContractShipmentEvent contractShipmentEvent;
	private Contractresource resource;

	@Autowired
	private ContractresourceService contractresourceService;
	@Autowired
	private ShipService shipService;
	@Autowired
	private ItemService itemService;
	@Autowired
	private ContractShipmentEventService contractShipmentEventService;
	@Autowired
	private BLResourceMappingService blResourceMappingService;
	@Autowired
	private PreInsuranceService preInsuranceService;
	@Autowired
	private FileTemplateService fileTemplateService;
	@Autowired
	private ApplicationContext context;
	@Autowired
	private ContractEventFileService contractEventFileService;
	@Autowired
	private ItemGroupService itemGroupService;
	@Autowired
	private CompanyService companyService;
	@Autowired
	private FtpService ftpService;
	private Upload upload;
	// 接收器
	private FtpFileReceiver receiver;
	//
	private Set<ContractEventFile> contractEventFileList = new HashSet<ContractEventFile>();
	private BeanItemContainer<FileTemplate> fileTemplateContainer;
	private BeanItemContainer<ContractEventFile> contractEventFileContainer;
	private Button createFileBtn;
	private ComboBox fileTemplateComboBox;

	// 当前所在的View，用来调用船刷新方法
	private VesselNominationView view;

	private final Logger logger = LoggerFactory.getLogger(VesselNominationCard.class);

	public VesselNominationCard(VesselNominationView view) {
		this.view = view;
	}

	// 初始化数据
	public void init(ContractShipmentEvent contractShipmentEvent, int index) {
		this.contractShipmentEvent = contractShipmentEvent;

		// 设置标题
		panel.setHeader("Resource:" + index);

		// 设置船信息
		Ship ship = contractShipmentEvent.getVessel();
		shipInfoCard.init(ship);

		// 设置资源信息
		resource = contractShipmentEvent.getContractresource();
		resoruceInfoCard.init(resource);

		if (resource.getDemurrageRate() != null) {
			demurrageRateValue.setValue(resource.getDemurrageRate());
		} else {
			demurrageRateValue.setValue("");
		}
		
		if(resource!=null){
			BigDecimal proAmount = contractresourceService.getProAmount(resource);
			insuredAmountValue.setValue(proAmount.toString());
		}
		
		// 设置附件信息
		// 初始化附件

		contractEventFileList.clear();
		if (contractShipmentEvent.getContractEventFileList() != null)
			contractEventFileList.addAll(contractShipmentEvent.getContractEventFileList());
		contractEventFileContainer.removeAllItems();
		contractEventFileContainer.addAll(contractEventFileList);
	}

	private void initData() {
		// 初始化船只
		initShip();

		// 初始化投保条款
		ItemGroup contractTypeGroup = new ItemGroup();
		contractTypeGroup.setId(ItemConstants.GROUP_INSURANCE_COVER);
		List<Item> insuranceCoverList = itemService.findByItemGroup(contractTypeGroup);
		insuranceCoverContainer.addAll(insuranceCoverList);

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

	public void initShip() {
		shipContainer.removeAllItems();
		shipContainer.addAll(shipService.findAll());
		
		List<Company> CounterpartyValueList = companyService
				.findActiveByCompanyTypeId(ItemEnum.getInstance().COMPANY_TYPE_COMMERCIAL_TRADER.getId());
		BeanItemContainer<Company> CounterpartyValueContainer = new BeanItemContainer<Company>(Company.class);
		brokerContainer.addAll(CounterpartyValueList);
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

		shipInfoCard = new ShipInfoCard();
		panel.addBodyContent(shipInfoCard);

		// 输入信息
		HorizontalLayout mainLayout = buildMainLayout();
		panel.addBodyContent(mainLayout);
	}

	private ContractShipmentEvent getContractShipmentEvent() {

		// ship
		if (shipValue.getValue() != null)
			contractShipmentEvent.setVessel((Ship) shipValue.getValue());

		// demurrageRate
		if (demurrageRateValue.getValue() == null || demurrageRateValue.getValue().equals(""))
			contractShipmentEvent.setDemurrageRate(null);
		else
			contractShipmentEvent.setDemurrageRate(new BigDecimal(demurrageRateValue.getValue()));

		// insured amount
		if (insuredAmountValue.getValue() == null || insuredAmountValue.getValue().equals(""))
			contractShipmentEvent.setInsuredAmount(null);
		else
			contractShipmentEvent.setInsuredAmount(new BigDecimal(insuredAmountValue.getValue()));

		// insurance Cover
		if (insuranceCoverValue.getValue() != null)
			contractShipmentEvent.setInsuranceCover((Item) insuranceCoverValue.getValue());

		// uponOBLValue
		if (uponOBLValue.getValue() == null || uponOBLValue.getValue().equals(""))
			contractShipmentEvent.setUponObl(null);
		else
			contractShipmentEvent.setUponObl(uponOBLValue.getValue());
		
		if(brokerValue!=null) {
			contractShipmentEvent.setBroker((Company)brokerValue.getValue());
		}else {
			contractShipmentEvent.setBroker(null);
		}
			

		return contractShipmentEvent;
	}

	private void initEvent() {
		// 新增船只
		addShip.addClickListener(e -> {
			Window window = (Window) context.getBean(CreateShipWindow.class, VesselNominationCard.this);
			UI.getCurrent().addWindow(window);
			window.addCloseListener(new CloseListener() {
				@Override
				public void windowClose(CloseEvent e) {
					view.refreshShip();
				}
			});
		});

		copyBtn.addClickListener((e) -> {

			ContractShipmentEvent event = new ContractShipmentEvent();
			if (shipValue.getValue() != null) {
				event.setVessel((Ship) shipValue.getValue());
			}
			if (demurrageRateValue.getValue() != null) {
				event.setDemurrageRate(new BigDecimal(demurrageRateValue.getValue()));
			}
			if (insuredAmountValue.getValue() != null) {
				event.setInsuredAmount(new BigDecimal(insuredAmountValue.getValue()));
			}
			if (insuranceCoverValue.getValue() != null) {
				event.setInsuranceCover((Item) insuranceCoverValue.getValue());
			}
			if (uponOBLValue.getValue() != null) {
				event.setUponObl(uponOBLValue.getValue());
			}

			view.copyData(event);

		});

		// 根据选择的船只展示其信息
		shipValue.addValueChangeListener(e -> {
			shipInfoCard.init((Ship) shipValue.getValue());
		});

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
						return;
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

	private GridLayout buildInfoLayout() {

		GridLayout mainInfo = new GridLayout(2, 7);
		mainInfo.addStyleName("erp-form");
		mainInfo.setWidth("100%");
		mainInfo.setSpacing(true);

		// ****************************** Line 1 *****************************
		// Ship
		Label shipLabel = new Label(StringConstants.SHIP_NAME);
		shipLabel.addStyleName("erp-form-label");
		mainInfo.addComponent(shipLabel, 0, 0);

		// 封装船下拉框以及新增船按钮
		HorizontalLayout shipLayout = new HorizontalLayout();
		mainInfo.addComponent(shipLayout, 1, 0);

		shipContainer = new BeanItemContainer<Ship>(Ship.class);
		shipValue = new ComboBox();
		shipValue.addStyleName("erp-form-control");
		shipValue.setContainerDataSource(shipContainer);
		shipValue.setImmediate(true);
		shipValue.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		shipValue.setNewItemsAllowed(true);
		shipValue.setItemCaptionPropertyId("name");
		shipLayout.addComponent(shipValue);
		
		shipValue.addValueChangeListener(e->{
			Ship ship = (Ship) shipValue.getValue();
			Company oldendorff = companyService.findByCodeAndCompanyType("OLDENDORFF",ItemEnum.getInstance().COMPANY_TYPE_SHIPMENT_OWNER.getItem());
			if(ship!=null&&oldendorff!=null&&ship.getOwnerId().intValue()==oldendorff.getId().intValue()){
				needLOA.setValue("Need LOA");
			}else{
				needLOA.setValue("");
			}
		});

		// Add Ship
		addShip = new Button(StringConstants.Add_Ship);
		addShip.addStyleName("erp-btn erp-primary");
		shipLayout.addComponent(addShip);

		copyBtn = new Button(StringConstants.Copy_To_Rest);
		copyBtn.addStyleName("erp-btn erp-primary");
		copyBtn.setVisible(false);
		shipLayout.addComponent(copyBtn);
		
		//broker
		Label brokerLabel = new Label(StringConstants.BROKER);
		brokerLabel.addStyleName("erp-form-label");
		mainInfo.addComponent(brokerLabel, 0, 1);

		// 封装船下拉框以及新增船按钮
		brokerContainer = new BeanItemContainer<Company>(Company.class);
		brokerValue = new ErpComboBox();
		brokerValue.addStyleName("erp-form-control");
		brokerValue.setContainerDataSource(brokerContainer);
		brokerValue.setImmediate(true);
		brokerValue.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		brokerValue.setNewItemsAllowed(true);
		
		mainInfo.addComponent(brokerValue, 1, 1);

		// Demurrage Rate
		Label demurrageRateLabel = new Label(StringConstants.Demurrage_Rate);
		demurrageRateLabel.addStyleName("erp-form-label");
		mainInfo.addComponent(demurrageRateLabel, 0, 2);

		demurrageRateValue = new TextField();

		demurrageRateValue.addStyleName("erp-form-control");
		mainInfo.addComponent(demurrageRateValue, 1, 2);
		demurrageRateValue.addValidator(new RegexpValidator("^\\d{1,10}(.\\d{0,3})?$",
				"Demurrage Rate is a BigDecimal and has 1-3 decimal places."));
		demurrageRateValue.addValueChangeListener(e -> {
			try {
				demurrageRateValue.validate();
			} catch (InvalidValueException invalidValueException) {
				NotificationUtil.show(invalidValueException.getMessage());
				demurrageRateValue.setValidationVisible(true);
			}
		});

		// ****************************** Line 2 *****************************
		// insured amount
		Label insuredAmountLabel = new Label(StringConstants.Insured_Amount);
		insuredAmountLabel.addStyleName("erp-form-label");
		mainInfo.addComponent(insuredAmountLabel, 0, 3);

		insuredAmountValue = new TextField();
		insuredAmountValue.addStyleName("erp-form-control");
		mainInfo.addComponent(insuredAmountValue, 1, 3);

		// insurance Cover
		Label insuranceCoverLabel = new Label(StringConstants.Insurance_Cover);
		insuranceCoverLabel.addStyleName("erp-form-label");
		mainInfo.addComponent(insuranceCoverLabel, 0, 4);

		insuranceCoverContainer = new BeanItemContainer<Item>(Item.class);
		insuranceCoverValue = new ComboBox();
		insuranceCoverValue.setContainerDataSource(insuranceCoverContainer);
		insuranceCoverValue.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		insuranceCoverValue.setItemCaptionPropertyId("name");
		insuranceCoverValue.addStyleName("erp-form-control");
		insuranceCoverValue.setRequired(true);
		insuranceCoverValue.setRequiredError("Insurance Cover can not be null.");
		mainInfo.addComponent(insuranceCoverValue, 1, 4);

		// ****************************** Line 3 *****************************
		// Upon OBL
		Label uponOBLLabel = new Label(StringConstants.Upon_OBL);
		uponOBLLabel.addStyleName("erp-form-label");
		mainInfo.addComponent(uponOBLLabel, 0, 5);

		uponOBLValue = new TextField();
		uponOBLValue.addStyleName("erp-form-control");
		mainInfo.addComponent(uponOBLValue, 1, 5);
		
		needLOA = new Label();
		needLOA.addStyleName("erp-form-label");
		mainInfo.addComponent(needLOA, 0, 6);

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

				// Delete Button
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

	public Boolean submit() {
		// Insurance Cover 验证不能为空
		if (insuranceCoverValue.getValue() == null || insuranceCoverValue.getValue().equals("")) {
			NotificationUtil.error("Insurance Cover can not be null.");
			return false;
		}
		// 当Insurance Cover值为No Insurance，Insured Amount不能为空
		ItemGroup ig = itemGroupService.findByName("Insurance Cover");
		Item it = itemService.findByItemGroupAndName(ig, StringConstants.No_Insurance);
		Item ic = (Item) insuranceCoverValue.getValue();
		if (insuranceCoverValue.getValue() != null && !it.getName().equals(ic.getName())) {
			if (insuredAmountValue.getValue() == null || insuredAmountValue.getValue().equals("")) {
				NotificationUtil.error("Insured Amount can not be null.");
				return false;
			}
		}

		ContractShipmentEvent contractShipmentEvent = getContractShipmentEvent();
		contractShipmentEventService.save(contractShipmentEvent, contractEventFileList);

		Contractresource resource = contractShipmentEvent.getContractresource();
		resource.setDemurrageRate(demurrageRateValue.getValue());
		if(contractShipmentEvent.getVessel()!=null)
			resource.setShipName(contractShipmentEvent.getVessel().getName());
		contractresourceService.save(resource);

		// BE-596 phyiscal项目下insurance增加一个pre-insurance的sheet
		Item insuranceCover = contractShipmentEvent.getInsuranceCover();
		BigDecimal insuredAmount = contractShipmentEvent.getInsuredAmount();

		if ((insuranceCover != null && insuranceCover.getId() != null) || insuredAmount != null) {
			PreInsurance preInsurance = preInsuranceService.findByResourceAndVessel(resource,
					contractShipmentEvent.getVessel());

			if (preInsurance == null) {
				preInsurance = new PreInsurance();

				preInsurance.setResource(resource);
				preInsurance.setVessel(contractShipmentEvent.getVessel());
				preInsurance.setCreateBy(getCurrentUser());
				preInsurance.setCreateDate(new Date());
			}

			preInsurance.setInsuranceCover(insuranceCover);
			preInsurance.setInsuredAmount(insuredAmount);
			preInsurance.setUpdateBy(getCurrentUser());
			preInsurance.setUpdateDate(new Date());

			preInsuranceService.save(preInsurance);
		}

		// 进口合同报船信息新增和修改后，自动检索所有CounterParty是该资源的出口资源，新增和修改对应的报船信息
		updateEvent(contractShipmentEvent);
		return true;
	}

	@Override
	public void sumbit(Ship ship) {
		initShip();
		shipValue.setValue(ship);
	}

	/**
	 * 进口合同报船信息新增和修改后，自动检索所有CounterParty是该资源的出口资源，新增和修改对应的报船信息 ZCX
	 */
	
	public void updateEvent(ContractShipmentEvent contractShipmentEvent) {
		if (contractShipmentEvent.getContract().getRoleId().getId() == ItemConstants.ITEM_ROLE_BUYER) { // 进口
			
			//DEG 和 MEG 进出口船不用同步
			if(contractShipmentEvent.getContractresource().getCommodityId().intValue()!=775 && contractShipmentEvent.getContractresource().getCommodityId().intValue()!=780) {
			// 报船
			Item item = itemService.findById(ItemConstants.ITEM_VESSEL_NOMINATION);
			List<Contractresource> ContractresourceList = contractresourceService
					.findByCounterpartyResource(contractShipmentEvent.getContractresource());
			for (Contractresource resource : ContractresourceList) {
				List<ContractShipmentEvent> eventList = contractShipmentEventService
						.findByContractresourceAndEventId(resource, item);
				ContractShipmentEvent event;
				// 对手的Event
				if (eventList.size() == 0) {
					event = new ContractShipmentEvent();

				} else {
					event = eventList.get(0);
				}
				
				event.setContract(resource.getContract());
				event.setContractresource(resource);
				event.setEventId(contractShipmentEvent.getEventId());
				event.setEventName(contractShipmentEvent.getEventName());
				event.setEventTime(new Date());
				event.setUpdatedTime(new Timestamp(new Date().getTime()));
				event.setUpdatedBy(getCurrentUser());
				event.setVessel(contractShipmentEvent.getVessel());
				event.setDemurrageRate(contractShipmentEvent.getDemurrageRate());
				event.setInsuredAmount(contractShipmentEvent.getInsuredAmount());
				event.setInsuranceCover(contractShipmentEvent.getInsuranceCover());
				event.setUponObl(contractShipmentEvent.getUponObl());

				contractShipmentEventService.save(event);
			
				if(contractShipmentEvent.getVessel()!=null)
					resource.setShipName(contractShipmentEvent.getVessel().getName());
				resource.setDemurrageRate(demurrageRateValue.getValue());
				contractresourceService.save(resource);
				
				/**
				 * 处理附件
				 */
				// 清空出口资源事件的所有附件
				Set<ContractEventFile> sellList = contractEventFileService.findByContractShipmentEvent(event);
				sellList.clear();
				// 当前进口资源事件的所有附件
				Set<ContractEventFile> buyList = contractEventFileService
						.findByContractShipmentEvent(contractShipmentEvent);
				for (ContractEventFile oneFile : buyList) {
					ContractEventFile copyFile = new ContractEventFile();
					copyFile.setAttachmentType(oneFile.getAttachmentType());
					copyFile.setEventLinkId(oneFile.getEventLinkId());
					copyFile.setEventLinkType(oneFile.getEventLinkType());
					copyFile.setFileDescription(oneFile.getFileDescription());
					copyFile.setFileLocation(oneFile.getFileLocation());
					copyFile.setFileName(oneFile.getFileName());
					copyFile.setUploadTime(oneFile.getUploadTime());
					copyFile.setUpLoadUser(oneFile.getUpLoadUser());
					copyFile.setContractShipmentEvent(event);

					contractEventFileService.save(oneFile);
				}

			}
			}

		} else {// 出口

		}
	}

	private User getCurrentUser() {
		return (User) VaadinSession.getCurrent().getAttribute(User.class.getName());
	}

	public void setBtnVisible(boolean isVisible) {
		copyBtn.setVisible(isVisible);
	}

	// 根据传入的event来设置输入组件中值
	public void updateData(ContractShipmentEvent contractShipmentEvent) {
		if (contractShipmentEvent.getVessel() != null) {
			shipValue.setValue(contractShipmentEvent.getVessel());
		} else {
			shipValue.setValue("");
		}

		if (contractShipmentEvent.getDemurrageRate() != null) {
			demurrageRateValue.setValue(NumberUtils.bigDecimalToString(contractShipmentEvent.getDemurrageRate()));
		} else {
			demurrageRateValue.setValue("");
		}

		if (contractShipmentEvent.getInsuredAmount() != null) {
			insuredAmountValue.setValue(NumberUtils.bigDecimalToString(contractShipmentEvent.getInsuredAmount()));
		} else {
			insuredAmountValue.setValue("");
		}

		if (contractShipmentEvent.getInsuranceCover() != null) {
			insuranceCoverValue.setValue(contractShipmentEvent.getInsuranceCover());
		} else {
			insuranceCoverValue.setValue("");
		}

		if (contractShipmentEvent.getUponObl() != null) {
			uponOBLValue.setValue(contractShipmentEvent.getUponObl());
		} else {
			uponOBLValue.setValue("");
		}

		if(contractShipmentEvent.getBroker()!=null) {
			brokerValue.setValue(contractShipmentEvent.getBroker());
		}
	}
}
