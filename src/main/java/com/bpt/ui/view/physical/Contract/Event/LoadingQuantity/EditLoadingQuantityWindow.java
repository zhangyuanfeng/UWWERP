package com.bpt.ui.view.physical.Contract.Event.LoadingQuantity;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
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

import com.bpt.entity.BLMapping;
import com.bpt.entity.BLResourceMapping;
import com.bpt.entity.Contract;
import com.bpt.entity.ContractEventFile;
import com.bpt.entity.ContractShipmentEvent;
import com.bpt.entity.Contractresource;
import com.bpt.entity.FileTemplate;
import com.bpt.entity.Item;
import com.bpt.entity.Ladingbill;
import com.bpt.entity.Port;
import com.bpt.entity.PriceIndex;
import com.bpt.entity.ResourceComponent;
import com.bpt.entity.Ship;
import com.bpt.entity.User;
import com.bpt.service.BLDDMappingService;
import com.bpt.service.BLMappingService;
import com.bpt.service.BLResourceMappingService;
import com.bpt.service.BillLadingService;
import com.bpt.service.ContractEventFileService;
import com.bpt.service.ContractService;
import com.bpt.service.ContractShipmentEventService;
import com.bpt.service.FileTemplateService;
import com.bpt.service.FtpService;
import com.bpt.service.PortService;
import com.bpt.service.ResourceComponentService;
import com.bpt.ui.component.ConfirmButton;
import com.bpt.ui.component.ErpComboBox;
import com.bpt.ui.component.FilePreviewWindow;
import com.bpt.ui.view.physical.Contract.Event.ResourceInfoCard;
import com.bpt.ui.view.physical.Contract.Event.template.DownloaderCertFile;
import com.bpt.ui.view.physical.Contract.MainDetail.template.ContractExcelTemplate;
import com.bpt.ui.view.physical.Contract.MainDetail.template.ContractTemplate;
import com.bpt.ui.view.physical.Contract.MainDetail.template.ContractWordTemplate;
import com.bpt.util.FileUtil;
import com.bpt.util.FtpFileReceiver;
import com.bpt.util.NotificationUtil;
import com.bpt.util.StringUtils;
import com.bpt.util.downloader.WaterRemarkContract;
import com.constant.ItemConstants;
import com.constant.StringConstants;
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
import com.vaadin.v7.ui.DateField;
import com.vaadin.ui.GridLayout;
import com.vaadin.v7.ui.HorizontalLayout;
import com.vaadin.v7.ui.Label;
import com.vaadin.ui.Panel;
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
public class EditLoadingQuantityWindow extends Window implements LadingbillSelect {
	private ContractShipmentEvent contractShipmentEvent;

	private Panel panel;
	@Autowired
	private FileTemplateService fileTemplateService;
	@Autowired
	private ApplicationContext context;
	@Autowired
	private ContractService contractService;
	@Autowired
	private ContractEventFileService contractEventFileService;
	@Autowired
	private PortService portService;
	@Autowired
	private ContractShipmentEventService contractShipmentEventService;
	@Autowired
	private BillLadingService billLadingService;
	@Autowired
	private BLResourceMappingService bLResourceMappingService;
	@Autowired
	private BLMappingService bLMappingService;
	@Autowired
	private ResourceComponentService resourceComponentService;
	@Autowired
	private FtpService ftpService;
	@Autowired
	private BLDDMappingService bLDDMappingService;

	// 上传
	private Upload upload;
	// 接收器
	private FtpFileReceiver receiver;
	private Set<ContractEventFile> contractEventFileList = new HashSet<ContractEventFile>();
	private BeanItemContainer<FileTemplate> fileTemplateContainer;
	private BeanItemContainer<ContractEventFile> contractEventFileContainer;
	private Button createFileBtn;
	private ComboBox fileTemplateComboBox;
	private ResourceInfoCard resoruceInfoCard;
	private ShipInfoCard shipInfoCard;
	private BeanItemContainer<Port> portOfLoadingContainer;
	private BeanItemContainer<Port> portOfDischargeContainer;
	private ErpComboBox portOfLoadingValue;
	private ErpComboBox portOfDischargeValue;
	private BeanItemContainer<BLResourceMapping> mappingContainer;
	private Button addLadingbill;
	SimpleDateFormat format = new SimpleDateFormat("yyy-MM-dd hh:mm:ss");
	private Button sumbit;
	private Table ladingBillTable;
	private Contract contract;
	private Contractresource resource;

	// 资源-提单映射
	private List<BLResourceMapping> bLResourceMappings = new ArrayList<>();
	// 提单
	private List<BLMapping> allBLMappings = new ArrayList<>();

	// 记录父级资源-占用量
	private Map<Ladingbill, BigDecimal> sourceMap = new HashMap<>();

	private final Logger logger = LoggerFactory.getLogger(EditLoadingQuantityWindow.class);

	public EditLoadingQuantityWindow() {
	}

	@PostConstruct
	private void init() {
		initUI();
		initEvent();
		initData();
	}

	private void initEvent() {
		sumbit.addClickListener(e -> {
			if (!checkSubmit())
				return;

			submit();
		});
		// 新增提单 zcx
		addLadingbill.addClickListener(e -> {
			if (portOfLoadingValue.getValue() == null) {
				NotificationUtil.error("Port Of Loading can not be null");
				return;
			}

			if (contract.getRoleId().getId().equals(ItemConstants.ITEM_ROLE_SELLER)) {
				// 卖盘
				SelectLaingbillWindow window = context.getBean(SelectLaingbillWindow.class, this);
				window.initData(resource.getCounterpartyResource(), sourceMap, currentLadingbill);
				UI.getCurrent().addWindow(window);
			} else {
				// 买盘
				if (bLResourceMappings.size() > 0) { // 如果之前有提单
														// 则取出第一次提单的日期赋值给当前提单
					BLResourceMapping bm = bLResourceMappings.get(0);

					BLResourceMapping mapping = new BLResourceMapping();
					Ladingbill ladingbill = new Ladingbill();
					ladingbill.setIssueDate(bm.getBl().getIssueDate());
					ladingbill.setIssuedPlace(StringUtils.ObjectToString(bm.getBl().getIssuedPlace()));
					ladingbill.setLoadingPort((Port) portOfLoadingValue.getValue());
					mapping.setBl(ladingbill);
					mapping.setContractResource(resource);
					bLResourceMappings.add(mapping);

				} else { // 如果之前没有提单 则取出同合同其他资源提单日期赋值给当前提单
					BLResourceMapping mapping = new BLResourceMapping();
					Ladingbill ladingbill = new Ladingbill();
					ladingbill.setIssueDate(bLResourceMappingService.findBLDateByContract(resource.getContract()));
					ladingbill.setLoadingPort((Port) portOfLoadingValue.getValue());
					mapping.setBl(ladingbill);
					mapping.setContractResource(resource);
					bLResourceMappings.add(mapping);
				}

				mappingContainer.removeAllItems();
				mappingContainer.addAll(bLResourceMappings);
			}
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

	private void initData() {

		// 初始化船只
		List<Port> ports = portService.findAll();
		portOfLoadingContainer.addAll(ports);
		portOfDischargeContainer.addAll(ports);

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

	private void initUI() {
		center();
		setModal(true);
		setCaption(StringConstants.EDIT);
		setWidth("1200px");

		// 面板
		panel = new Panel();
		setContent(panel);

		// 主布局
		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.setMargin(true);
		mainLayout.setSpacing(true);
		panel.setContent(mainLayout);

		// 资源常规信息
		resoruceInfoCard = new ResourceInfoCard(context);
		mainLayout.addComponent(resoruceInfoCard);

		// 船信息

		shipInfoCard = new ShipInfoCard();
		mainLayout.addComponent(shipInfoCard);

		// 输入信息
		HorizontalLayout inputLayout = buildMainLayout();
		mainLayout.addComponent(inputLayout);

		sumbit = new Button(StringConstants.SUBMIT);
		sumbit.addStyleName("erp-btn erp-primary");
		mainLayout.addComponent(sumbit);
	}

	// 输入信息，包括基本字段以及附件
	private HorizontalLayout buildMainLayout() {

		// 水平布局
		HorizontalLayout mainLayout = new HorizontalLayout();
		mainLayout.setWidth("100%");

		// 左侧录入信息
		VerticalLayout infoLayout = buildInfoLayout();
		mainLayout.addComponent(infoLayout);
		mainLayout.setExpandRatio(infoLayout, 2.0f);

		// 右侧附件信息
		VerticalLayout fileLayout = buildFileLayout();
		mainLayout.addComponent(fileLayout);
		mainLayout.setExpandRatio(fileLayout, 1.0f);

		return mainLayout;
	}

	// 录入信息
	private VerticalLayout buildInfoLayout() {
		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.setSpacing(true);

		GridLayout formLayout = buildFormLayout();
		mainLayout.addComponent(formLayout);

		addLadingbill = new Button(StringConstants.Add_BillLading);
		addLadingbill.addStyleName("erp-btn erp-primary");
		mainLayout.addComponent(addLadingbill);

		ladingBillTable = buildLadingBillTable();
		mainLayout.addComponent(ladingBillTable);

		return mainLayout;
	}

	// 提单表格
	private Table buildLadingBillTable() {
		Table table = new Table();
		table.addStyleName("erp-table erp-table-striped");
		table.setPageLength(5);
		table.setWidth("100%");
		table.setColumnHeader("lotNo", StringConstants.Lot_No);
		table.setColumnHeader("sourceBLRef", StringConstants.Source_BL_NO);
		table.setColumnHeader("blRef", StringConstants.BL_NO);
		table.setColumnHeader("issueDate", StringConstants.BL_Date);
		table.setColumnHeader("issuedPlace", StringConstants.BL_Issued_Place);
		table.setColumnHeader("weight", StringConstants.Load_Qty);
		table.setColumnHeader("action", StringConstants.ACTION);

		mappingContainer = new BeanItemContainer<BLResourceMapping>(BLResourceMapping.class);
		table.setContainerDataSource(mappingContainer);

		DecimalFormat df = new DecimalFormat("######################.#####");

		// 在表格中的序列号，从1开始
		table.addGeneratedColumn("lotNo", new ColumnGenerator() {
			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				BLResourceMapping mapping = (BLResourceMapping) itemId;
				int index = 0;
				for (BLResourceMapping bLResourceMapping : bLResourceMappings) {
					if (mapping == bLResourceMapping) {
						break;
					}
					index++;
				}

				return new Label("" + (index + 1));
			}
		});

		// 买盘提单号
		table.addGeneratedColumn("sourceBLRef", new ColumnGenerator() {

			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				BLResourceMapping mapping = (BLResourceMapping) itemId;
				Ladingbill ladingbill = mapping.getBl();
				Label blRefValue = new Label(getParentLadingbill(ladingbill));
				blRefValue.setWidth("120px");
				return blRefValue;
			}
		});
		// 提单号
		table.addGeneratedColumn("blRef", new ColumnGenerator() {

			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				BLResourceMapping mapping = (BLResourceMapping) itemId;
				Ladingbill ladingbill = mapping.getBl();
				TextField blRefValue = new TextField();
				blRefValue.setWidth("150px");
				if (ladingbill.getBlRef() != null) {
					blRefValue.setValue(ladingbill.getBlRef());
				}
				blRefValue.addValueChangeListener(e -> {
					if (!blRefValue.getValue().equals(""))
						ladingbill.setBlRef(blRefValue.getValue());
					else
						ladingbill.setBlRef(null);
				});

				// blRefValue.setReadOnly(contract.getRoleId().getId().equals(ItemConstants.ITEM_ROLE_SELLER));

				return blRefValue;
			}
		});

		// 提单日
		table.addGeneratedColumn("issueDate", new ColumnGenerator() {

			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				BLResourceMapping mapping = (BLResourceMapping) itemId;
				Ladingbill ladingbill = mapping.getBl();
				DateField issueDateValue = new DateField();
				issueDateValue.setWidth("150px");
				if (ladingbill.getIssueDate() != null) {
					issueDateValue.setValue(ladingbill.getIssueDate());
				}
				issueDateValue.addValueChangeListener(e -> {
					if (issueDateValue.getValue() != null)
						ladingbill.setIssueDate(issueDateValue.getValue());
					else
						ladingbill.setIssueDate(null);
				});

				// issueDateValue.setReadOnly(contract.getRoleId().getId().equals(ItemConstants.ITEM_ROLE_SELLER));

				return issueDateValue;
			}
		});

		table.addGeneratedColumn("issuedPlace", new ColumnGenerator() {

			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				BLResourceMapping mapping = (BLResourceMapping) itemId;
				Ladingbill ladingbill = mapping.getBl();
				TextField placeValue = new TextField();
				placeValue.setWidth("150px");
				if (ladingbill.getIssuedPlace() != null) {
					placeValue.setValue(ladingbill.getIssuedPlace());
				}
				placeValue.addValueChangeListener(e -> {
					if (!placeValue.getValue().equals(""))
						ladingbill.setIssuedPlace(placeValue.getValue());
					else
						ladingbill.setIssuedPlace(null);
				});

				// placeValue.setReadOnly(contract.getRoleId().getId().equals(ItemConstants.ITEM_ROLE_SELLER));

				return placeValue;
			}
		});

		// 提单量
		table.addGeneratedColumn("weight", new ColumnGenerator() {

			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				BLResourceMapping mapping = (BLResourceMapping) itemId;
				Ladingbill ladingbill = mapping.getBl();
				TextField weightValue = new TextField();
				weightValue.addValidator(new RegexpValidator("^[-+]?[0-9]+(.\\d{0,5})?$",
						"The weight is a BigDecimal and has 1-5 decimal places."));
				weightValue.setWidth("150px");
				if (ladingbill.getWeight() != null) {
					weightValue.setValue(df.format(ladingbill.getWeight()));
				}
				weightValue.addValueChangeListener(e -> {
					String val = weightValue.getValue();
					String newstr = weightValue.getValue().trim().replaceAll(",", "");

					if (!val.equals(newstr)) {
						weightValue.setValue(newstr);
						return;
					}
					weightValue.validate();

					BigDecimal value = new BigDecimal("0");
					if (!weightValue.getValue().equals("")) {
						value = new BigDecimal(weightValue.getValue());
					}
					actionValue(mapping, value);
					weightValue.setValue(df.format(value));
				});

				// weightValue.setReadOnly(contract.getRoleId().getId().equals(ItemConstants.ITEM_ROLE_SELLER));

				return weightValue;
			}
		});

		// action
		table.addGeneratedColumn("action", new ColumnGenerator() {

			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				BLResourceMapping mapping = (BLResourceMapping) itemId;
				// if(mapping.getBl().getStatus()==null){
				ConfirmButton deleteLadingbill = new ConfirmButton(StringConstants.DELETE,
						StringConstants.CONFIRM_DELETE);
				deleteLadingbill.setEnabled(checkLadingbill(mapping.getBl()));
				deleteLadingbill.addClickListener(e -> {
					deleteLadingbill(mapping);
				});
				return deleteLadingbill;

			}
		});
		table.setVisibleColumns("lotNo", "sourceBLRef", "blRef", "issueDate", "issuedPlace", "weight", "action");

		return table;
	}

	private String getParentLadingbill(Ladingbill childLadingbill) {
		for (BLMapping mapping : allBLMappings) {
			if (mapping.getChildBL() == childLadingbill)
				return mapping.getParentBL().getBlRef();
		}
		return "";
	}

	private void actionValue(BLResourceMapping mapping, BigDecimal value) {
		Ladingbill child = mapping.getBl();
		BLMapping actionBLMapping = null;
		for (BLMapping bLMapping : allBLMappings) {
			if (bLMapping.getChildBL() == child) {
				actionBLMapping = bLMapping;
				break;
			}
		}
		if (actionBLMapping != null) {
			Ladingbill parent = actionBLMapping.getParentBL();
			BigDecimal tempValue = sourceMap.get(parent);
			sourceMap.put(parent, tempValue.add(value).subtract(child.getWeight()));
		}
		child.setWeight(value);
	}

	private boolean checkLadingbill(Ladingbill ladingbill) {
		if (ladingbill.getId() == null || (bLMappingService.findByParentBL(ladingbill).size() == 0&&bLDDMappingService.findByBl(ladingbill).size()==0))
			return true;
		return false;
	}

	private List<BLResourceMapping> deleteBLResourceMappings = new ArrayList<>();

	private void deleteLadingbill(BLResourceMapping mapping) {
		// 删除提单资源

		int index = 0;
		for (BLResourceMapping bLResourceMapping : bLResourceMappings) {
			if (bLResourceMapping == mapping) {
				break;
			}
			index++;
		}
		bLResourceMappings.remove(index);

		if (mapping.getId() != null) {
			deleteBLResourceMappings.add(mapping);
		}
		// 删除提单提单
		Ladingbill child = mapping.getBl();
		BLMapping deleteBLMapping = null;
		index = 0;
		for (BLMapping bLMapping : allBLMappings) {
			if (bLMapping.getChildBL() == child) {
				deleteBLMapping = bLMapping;
				break;
			}
			index++;
		}
		if (deleteBLMapping != null) {
			Ladingbill parent = deleteBLMapping.getParentBL();
			BigDecimal tempValue = sourceMap.get(parent);
			sourceMap.put(parent, tempValue.subtract(child.getWeight()));
			allBLMappings.remove(index);
			logger.debug(parent.getBlRef());
			logger.debug(sourceMap.get(parent).toString());
		}

		// 直接从容器中删除，是否也行？能同步吗？
		mappingContainer.removeAllItems();
		mappingContainer.addAll(bLResourceMappings);

	}

	private GridLayout buildFormLayout() {
		// 录入信息
		GridLayout mainInfo = new GridLayout(2, 2);
		mainInfo.addStyleName("erp-form");
		mainInfo.setWidth("100%");
		mainInfo.setSpacing(true);

		// ****************************** Line 1 *****************************
		// Port of Loading
		Label portOfLoadingLabel = new Label(StringConstants.Port_of_Loading);
		portOfLoadingLabel.addStyleName("erp-form-label");
		mainInfo.addComponent(portOfLoadingLabel, 0, 0);

		portOfLoadingContainer = new BeanItemContainer<Port>(Port.class);
		portOfLoadingValue = new ErpComboBox();
		portOfLoadingValue.addStyleName("erp-form-control");
		portOfLoadingValue.setRequired(true);
		portOfLoadingValue.setRequiredError("Port Of Loading can not be null.");
		portOfLoadingValue.setContainerDataSource(portOfLoadingContainer);
		mainInfo.addComponent(portOfLoadingValue, 1, 0);

		// ****************************** Line 2 *****************************
		// Port of Discharge
		Label portOfDischargeLabel = new Label(StringConstants.Port_of_Discharge);
		portOfDischargeLabel.addStyleName("erp-form-label");
		mainInfo.addComponent(portOfDischargeLabel, 0, 1);

		portOfDischargeContainer = new BeanItemContainer<Port>(Port.class);
		portOfDischargeValue = new ErpComboBox();
		portOfDischargeValue.addStyleName("erp-form-control");
		portOfDischargeValue.setContainerDataSource(portOfDischargeContainer);
		mainInfo.addComponent(portOfDischargeValue, 1, 1);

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
					deleteFile(contractEventFile);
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

	private void deleteFile(ContractEventFile contractEventFile) {
		try {
			ftpService.deleteFile("EventFile", contractEventFile.getFileLocation());
			
			// 删除
			if (contractEventFile.getId() != null) {
				contractEventFileService.delete(contractEventFile);
			}

			contractEventFileList.remove(contractEventFile);
			contractEventFileContainer.removeAllItems();
			contractEventFileContainer.addAll(contractEventFileList);
		} catch (Exception e) {
			NotificationUtil.error(e.getMessage());
		}
		

	}

	// 初始化数据
	public void init(ContractShipmentEvent contractShipmentEvent) {
		this.contractShipmentEvent = contractShipmentEvent;
		resource = contractShipmentEvent.getContractresource();
		contract = this.resource.getContract();

		if (!contract.getRoleId().getId().equals(ItemConstants.ITEM_ROLE_SELLER))
			ladingBillTable.removeGeneratedColumn("sourceBLRef");

		// 显示卖盘资源信息
		resoruceInfoCard.init(resource);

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
		shipInfoCard.init(ship);

		// 装港
		portOfLoadingValue.setValue(contractShipmentEvent.getLoadingPort());

		// 资源-提单
		bLResourceMappings = bLResourceMappingService.findByContractResource(resource);
		mappingContainer.removeAllItems();
		mappingContainer.addAll(bLResourceMappings);

		// 初始化装港
		if (!bLResourceMappings.isEmpty()) {
			Ladingbill ladingbill = bLResourceMappings.get(0).getBl();
			Port portOfLoading = null;
			Port portOfDischarge = null;
			if (ladingbill.getLoadingPort() != null)
				portOfLoading = ladingbill.getLoadingPort();
			if (ladingbill.getDischargePort() != null)
				portOfDischarge = ladingbill.getDischargePort();
			initPort(portOfLoading, portOfDischarge);
		}

		// 计算父级提单的占用量
		for (BLResourceMapping bLResourceMapping : bLResourceMappings) {
			BLMapping blMapping = bLMappingService.findByChildBL(bLResourceMapping.getBl());
			if (blMapping != null) {
				// 为了确保bLResourceMapping中child与allBLmappings指针一致
				blMapping.setChildBL(bLResourceMapping.getBl());
				allBLMappings.add(blMapping);
				Ladingbill parentLadingbill = blMapping.getParentBL();
				Ladingbill childLadingbill = blMapping.getChildBL();
				BigDecimal tempVlaue = new BigDecimal("0");
				if (sourceMap.containsKey(parentLadingbill))
					tempVlaue = sourceMap.get(parentLadingbill);
				sourceMap.put(parentLadingbill, tempVlaue.add(childLadingbill.getWeight()));

				currentLadingbill.add(childLadingbill);
			}

		}

		// 附件信息
		contractEventFileList.clear();
		if (contractShipmentEvent.getContractEventFileList() != null)
			contractEventFileList.addAll(contractShipmentEvent.getContractEventFileList());
		contractEventFileContainer.removeAllItems();
		contractEventFileContainer.addAll(contractEventFileList);
	}

	private void initPort(Port portOfLoading, Port portOfDischarge) {
		if (portOfLoading != null)
			portOfLoadingValue.setValue(portOfLoading);
		if (portOfDischarge != null)
			portOfDischargeValue.setValue(portOfDischarge);
	}

	private Set<Ladingbill> currentLadingbill = new HashSet<>();

	private void submit() {
		if (portOfLoadingValue.getValue() == null) {
			NotificationUtil.error("Port Of Loading can not be null");
			return;
		}

		ContractShipmentEvent contractShipmentEvent = getContractShipmentEvent();
		contractShipmentEventService.save(contractShipmentEvent, contractEventFileList);

		for (BLResourceMapping mapping : deleteBLResourceMappings) {
			Ladingbill ladingbill = mapping.getBl();

			BLMapping bLMapping = bLMappingService.findByChildBL(ladingbill);
			if (bLMapping != null) {
				bLMappingService.delete(bLMapping);
			}

			bLResourceMappingService.delete(mapping);
			resourceComponentService.deleteByBl(ladingbill);
			billLadingService.delete(ladingbill);
		}

		for (BLResourceMapping mapping : bLResourceMappings) {
			Ladingbill bill = mapping.getBl();

			if (bill.getId() != null) {
				Ladingbill oldBill = billLadingService.findById(bill.getId());
				if (!bill.getBlRef().equals(oldBill.getBlRef())) {
					List<ResourceComponent> componentList = resourceComponentService.findByBl(oldBill);
					for (ResourceComponent component : componentList) {
						String oldName = component.getComponentValueStage();
						if (oldName.indexOf("|") > 0) {
							String newName = bill.getBlRef() + oldName.substring(oldName.indexOf("|"));
							component.setComponentValueStage(newName);
							resourceComponentService.save(component);
						}
					}
				}
				
				Port prvPort = bill.getLoadingPort();
				if(prvPort!=null&&prvPort.getId().intValue()!= ((Port) portOfLoadingValue.getValue()).getId().intValue()){
					List<ResourceComponent> componentList = resourceComponentService.findByBl(bill);
					for (ResourceComponent component : componentList) {
						String oldName = component.getComponentValueStage();
						if (oldName.indexOf("|Load|"+prvPort.getName()) > 0) {
							String newName = bill.getBlRef()+"|Load|"+((Port) portOfLoadingValue.getValue()).getName();
							component.setComponentValueStage(newName);
							resourceComponentService.save(component);
						}
					}
				}
			}

			bill.setLoadingPort((Port) portOfLoadingValue.getValue());

			// 非必选
			if (portOfDischargeValue.getValue() == null)
				bill.setDischargePort(null);
			else
				bill.setDischargePort((Port) portOfDischargeValue.getValue());

			billLadingService.save(bill);
			bLResourceMappingService.save(mapping);
			
			List<Ladingbill> childBLList = bLMappingService.findByParentBL(bill);
			
			for(Ladingbill childBL:childBLList) {
				if (bill.getLoadingPort().getId().intValue()!= childBL.getLoadingPort().getId().intValue()) {
					List<ResourceComponent> componentList = resourceComponentService.findByBl(childBL);
					for (ResourceComponent component : componentList) {
						String oldName = component.getComponentValueStage();
						if (oldName.indexOf("|Load|") > 0) {
							String newName = oldName.replace(childBL.getLoadingPort().getName(), bill.getLoadingPort().getName());
							component.setComponentValueStage(newName);
							resourceComponentService.save(component);
						}
					}
				}
				
				//同步进口提单装卸港到出口
				childBL.setLoadingPort(bill.getLoadingPort());
				childBL.setDischargePort(bill.getDischargePort());
				childBL.setIssueDate(bill.getIssueDate());
				childBL.setIssuedPlace(bill.getIssuedPlace());
				billLadingService.save(childBL);
			}

			// 去修改相应提单中的湿吨重量指标数值
			PriceIndex priceComponent = new PriceIndex();
			priceComponent.setId(ItemConstants.PRICE_INDEX_WMT);

			ResourceComponent resourcecomponent = resourceComponentService
					.findByContractresourceAndBlAndDisportDeclarationAndPriceComponentAndEvent(
							mapping.getContractResource(), bill, null, priceComponent, null);

			if (resourcecomponent != null) {
				resourcecomponent.setComponentValueStage(bill.getBlRef() + "|Load|" + bill.getLoadingPort().getName());
				resourcecomponent.setValue(bill.getWeight());
				resourceComponentService.save(resourcecomponent);
			} else {
				ResourceComponent newresourcecomponentEvent = new ResourceComponent();
				newresourcecomponentEvent.setContractresource(mapping.getContractResource());
				newresourcecomponentEvent.setPriceComponent(priceComponent);
				newresourcecomponentEvent.setBl(bill);
				newresourcecomponentEvent
						.setComponentValueStage(bill.getBlRef() + "|Load|" + bill.getLoadingPort().getName());
				newresourcecomponentEvent.setValue(bill.getWeight());
				resourcecomponent = resourceComponentService.save(newresourcecomponentEvent);
			}
			
			if(resourcecomponent!=null){
	
				// 还需要结合水份进行干吨重量指标数值的计算
				// 获取湿吨重量
				BigDecimal wmt = resourcecomponent.getValue();
	
				// 获取水份，如果没有，不用处理水份指标，按0来计算即可
				PriceIndex moisturePriceIndex = new PriceIndex();
				moisturePriceIndex.setId(ItemConstants.PRICE_INDEX_Moisture);
				ResourceComponent moistureComponent = resourceComponentService
						.findByContractresourceAndBlAndDisportDeclarationAndPriceComponentAndEvent(
								mapping.getContractResource(), bill, null, moisturePriceIndex, null);
	
				BigDecimal moisture = new BigDecimal("0");
				if (moistureComponent != null && moistureComponent.getValue()!=null) 
					moisture = moistureComponent.getValue();
	
				BigDecimal dmt = wmt.multiply(new BigDecimal("100").subtract(moisture)).divide(new BigDecimal(100), 5,
						BigDecimal.ROUND_HALF_UP);
	
				// 处理干吨指标
				PriceIndex dmtPriceIndex = new PriceIndex();
				dmtPriceIndex.setId(ItemConstants.PRICE_INDEX_DMT);
				ResourceComponent dmtComponent = resourceComponentService
						.findByContractresourceAndBlAndDisportDeclarationAndPriceComponentAndEvent(
								mapping.getContractResource(), bill, null, dmtPriceIndex, null);
	
				if (dmtComponent != null) {
					dmtComponent.setComponentValueStage(bill.getBlRef() + "|Load|" + bill.getLoadingPort().getName());
					dmtComponent.setValue(dmt);
					resourceComponentService.save(dmtComponent);
				} else {
					dmtComponent = new ResourceComponent();
					dmtComponent.setContractresource(mapping.getContractResource());
					dmtComponent.setPriceComponent(dmtPriceIndex);
					dmtComponent.setBl(bill);
					dmtComponent.setComponentValueStage(bill.getBlRef() + "|Load|" + bill.getLoadingPort().getName());
					dmtComponent.setValue(dmt);
					resourceComponentService.save(dmtComponent);
				}
			}
		}

		// 卖盘
		if (contract.getRoleId().getId().equals(ItemConstants.ITEM_ROLE_SELLER)) {

			for (BLMapping blMapping : allBLMappings) {
				bLMappingService.save(blMapping);
			}

		}

		this.close();
	}

	private ContractShipmentEvent getContractShipmentEvent() {

		// portOfLoading
		if (portOfLoadingValue.getValue() == null)
			contractShipmentEvent.setLoadingPort(null);
		else
			contractShipmentEvent.setLoadingPort((Port) portOfLoadingValue.getValue());

		return contractShipmentEvent;
	}

	@Override
	public void setLading(Map<Ladingbill, BigDecimal> tempMap) {
		Set<Entry<Ladingbill, BigDecimal>> entrys = tempMap.entrySet();
		for (Entry<Ladingbill, BigDecimal> entry : entrys) {
			Ladingbill parent = entry.getKey();
			BigDecimal value = entry.getValue();
			// ZCX
			Ladingbill child = new Ladingbill();
			if (bLResourceMappings.size() > 0) { // 如果之前有提单 则取出第一次提单的日期赋值给当前提单
				BLResourceMapping bm = bLResourceMappings.get(0);
				// 新建
				child.setWeight(value);
				child.setIssueDate(bm.getBl().getIssueDate());
				child.setIssuedPlace(StringUtils.ObjectToString(bm.getBl().getIssuedPlace()));
			} else {
				// 新建
				child.setWeight(value);
				// child.setIssueDate(new Date());
				// BE-518 出口合同 分提单界面 提单日期 可以从进口提单代出
				child.setIssueDate(parent.getIssueDate());
			}
			child.setIssuedPlace(parent.getIssuedPlace());
			child.setBlRef(parent.getBlRef());

			BLMapping newBLMapping = new BLMapping();
			newBLMapping.setChildBL(child);
			newBLMapping.setParentBL(parent);
			allBLMappings.add(newBLMapping);

			BLResourceMapping newBLResourceMapping = new BLResourceMapping();
			newBLResourceMapping.setBl(child);
			newBLResourceMapping.setContractResource(resource);
			bLResourceMappings.add(newBLResourceMapping);

			BigDecimal tempValue = new BigDecimal(0);
			if (sourceMap.containsKey(parent))
				tempValue = sourceMap.get(parent);
			sourceMap.put(parent, tempValue.add(value));
		}
		mappingContainer.removeAllItems();
		mappingContainer.addAll(bLResourceMappings);
	}

	public boolean checkSubmit() {
		if (ObjectUtils.isEmpty(bLResourceMappings)) {
			NotificationUtil.error("Please Add BillLading!");
			return false;
		}

		BigDecimal quantityTotal = new BigDecimal(0);
		for (BLResourceMapping mapping : bLResourceMappings) {
			if (mapping.getBl() == null)
				continue;

			if (StringUtils.isTrimEmpty(mapping.getBl().getIssuedPlace())) {
				NotificationUtil.error("The BL Issued Place can not be null.");
				return false;
			}

			Ladingbill bl = mapping.getBl();

			if (bl.getBlRef() == null) {
				NotificationUtil.error("BL must has BL NO");
				return false;
			}

			int count = 0;
			for (BLResourceMapping newmapping : bLResourceMappings) {
				Ladingbill newbl = newmapping.getBl();
				if (newbl.getBlRef() == null) {
					NotificationUtil.error("BL must has BL NO.");
					return false;
				}
				if (newbl.getBlRef().equals(bl.getBlRef())) {
					count++;
				}
			}
			if (count > 1) {
				NotificationUtil.error("BL NO can not be same.");
				return false;
			}

			BigDecimal weight = new BigDecimal("0");
			if (mapping.getBl().getWeight() != null)
				weight = mapping.getBl().getWeight();

			quantityTotal = quantityTotal.add(weight);
		}

		BigDecimal quantity = resource.getQuantity() == null ? new BigDecimal("0") : resource.getQuantity();

		BigDecimal toleranceMinus = resource.getToleranceMinus() == null ? new BigDecimal("0")
				: resource.getToleranceMinus();
		toleranceMinus = new BigDecimal(100).subtract(toleranceMinus);

		BigDecimal tolerancePlus = resource.getTolerancePlus() == null ? new BigDecimal("0")
				: resource.getTolerancePlus();
		tolerancePlus = new BigDecimal(100).add(tolerancePlus);

		BigDecimal quantityMinus = quantity.multiply(toleranceMinus).divide(new BigDecimal(100));
		BigDecimal quantityPlus = quantity.multiply(tolerancePlus).divide(new BigDecimal(100));

		if (quantityMinus.compareTo(quantityTotal) > 0) {
			NotificationUtil.error("The total Qty must be greater than " + toleranceMinus + "% of the "
					+ resource.getResourceRef() + "'s Qty.");
			return false;
		}

		if (quantityTotal.compareTo(quantityPlus) > 0) {
			NotificationUtil.error("The total Qty must be less than " + tolerancePlus + "% of the "
					+ resource.getResourceRef() + "'s Qty.");
			return false;
		}
		
//		if(resource.getContract().getRoleId().getId() == ItemConstants.ITEM_ROLE_SELLER) {
//			//销售合同
//			BigDecimal oldAmount = billLadingService.getLoadTotalQty(resource);
//			
//			if(oldAmount.compareTo(new BigDecimal("0"))>0 && oldAmount.compareTo(quantityTotal)!=0){
//				//Total BL Qty Change,check all invoice have payment
//				if(!contractService.invoiceWithSettleByResource(resource)) {
//					NotificationUtil.error("The total Qty cannot be changed until all unpayment invoice be canceled!");
//					return false;
//				}
//			}
//		}

		return true;
	}

	private User getCurrentUser() {
		return (User) VaadinSession.getCurrent().getAttribute(User.class.getName());
	}
}
