package com.bpt.ui.view.physical.Contract.loi;


import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.Vector;

import javax.annotation.PostConstruct;


import org.activiti.engine.FormService;
import org.activiti.engine.RepositoryService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;


import com.bpt.configure.FtpHelper;
import com.bpt.configure.FtpSource;
import com.bpt.entity.BLDDMapping;
import com.bpt.entity.Company;
import com.bpt.entity.Contract;
import com.bpt.entity.ContractEventFile;
import com.bpt.entity.ContractPayment;
import com.bpt.entity.ContractShipmentEvent;
import com.bpt.entity.Contractresource;
import com.bpt.entity.DisportDeclaration;
import com.bpt.entity.Item;
import com.bpt.entity.Ladingbill;
import com.bpt.entity.LcResourceMapping;
import com.bpt.activiti.view.ConfirmLoiView;
import com.bpt.entity.Loi;
import com.bpt.entity.Port;
import com.bpt.service.BLDDMappingService;
import com.bpt.service.CompanyService;
import com.bpt.service.ContractEventFileService;
import com.bpt.service.ContractShipmentEventService;
import com.bpt.service.ContractresourceService;
import com.bpt.service.DisportDeclarationService;
import com.bpt.service.ItemService;
import com.bpt.service.LCResourceService;
import com.bpt.service.LoiService;
import com.bpt.ui.component.ERPPanel;
import com.bpt.ui.view.physical.Contract.LC.template.WordTemplate;
import com.bpt.ui.view.physical.Contract.loi.template.IssueContactSheet;
import com.bpt.util.FtpFileReceiver;
import com.constant.ItemConstants;
import com.constant.StringConstants;
import com.vaadin.data.util.BeanItemContainer;
import com.vaadin.server.FileDownloader;
import com.vaadin.server.FontAwesome;
import com.vaadin.server.StreamResource;
import com.vaadin.ui.AbstractSelect.ItemCaptionMode;
import com.vaadin.ui.Alignment;
import com.vaadin.ui.Button;
import com.vaadin.ui.ComboBox;
import com.vaadin.ui.GridLayout;
import com.vaadin.ui.HorizontalLayout;
import com.vaadin.ui.Label;
import com.vaadin.ui.Panel;
import com.vaadin.ui.Table;
import com.vaadin.ui.Table.ColumnGenerator;
import com.vaadin.ui.TextField;
import com.vaadin.ui.Upload;
import com.vaadin.ui.VerticalLayout;
import com.vaadin.ui.Window;

@SuppressWarnings("serial")
@Component
@Scope("prototype")
public class BrowseLoiWindow extends Window {
	@Autowired
	private ItemService itemService;
	@Autowired
	private CompanyService companyService;
	@Autowired
	private LoiService loiService;
	@Autowired
	private ContractShipmentEventService contractShipmentEventService;
	@Autowired
	private ContractresourceService contractresourceService;
	@Autowired
	private DisportDeclarationService disportDeclarationService;
	@Autowired
	private BLDDMappingService blDDMappingService;
	@Autowired
	private LCResourceService lcResourceService;
	@Autowired
	private RepositoryService repositoryService;
	@Autowired
	private FormService formService;

	private ComboBox resourceValue;
	private Label vesselValue;
	private Label brandValue;
	private Label blAmountValue;
	private Label blDateValue;
	private ComboBox importDeliverValue;
	private ComboBox issuerValue;
	private ComboBox importIssuerValue;
	private Label agentValue;
	private ComboBox disportValue;
	private Label agentNominationValue;
	private Label vesselMovementValue;
	private Label lcStatusValue;
	private Label counterPartyValue;
	private Label lcCounterPartyValue;
	private ComboBox deliverValue;
	private TextField remarkValue;
	private Button downloadFile;
	private BeanItemContainer<Contractresource> resourceContainer;
	private BeanItemContainer<Company> deliverContainer;
	private BeanItemContainer<Port> portContainer;
	private Loi loi;
	private Contract contract;
	
	private Table attachmentTable;
	private Upload upload;
	private BeanItemContainer<ContractEventFile> loiEventFileContainer;
	private Set<ContractEventFile> contractEventFileList = new HashSet<ContractEventFile>();
	private Map<ContractEventFile, byte[]> contractEventFileMap = new HashMap<>();
	private FtpHelper ftpSource;
	@Autowired
	private ContractEventFileService contractEventFileService;
	
	@Autowired
	private ApplicationContext context;
	@Autowired
	private ConfirmLoiView loiv;
	@PostConstruct
	private void init() {
		initUI();
	}
	public void initData(Loi loi) {
		this.loi = loi;
		this.contract = loi.getContract();
		
		List<Contractresource> ContractresourceList = contractresourceService.findByContract(contract);
		resourceContainer.removeAllItems();
		resourceContainer.addAll(ContractresourceList);
		
		Company psu = new Company();
		psu.setId(ItemConstants.COMPANY_PSU);
		
		resourceValue.setValue(loi.getResource());
		disportValue.setValue(loi.getDisport());
		if(loi.getRemark()!=null){
			remarkValue.setValue(loi.getRemark());
		}else{
			remarkValue.setValue("");
		}
		
		
		if(loi.getDeliver()!=null){
			deliverValue.setValue(loi.getDeliver());
		}else{
			deliverValue.setValue(psu);
		}
		
		if(loi.getImportIssuer()!=null){
			importIssuerValue.setValue(loi.getImportIssuer());
		}else{
			importIssuerValue.setValue(psu);
		}
		
		if(loi.getIssuer()!=null){
			issuerValue.setValue(loi.getIssuer());
		}else{
			
		}
		
		if(loi.getImportDeliver()!=null){
			importDeliverValue.setValue(loi.getImportDeliver());
		}else{
			importDeliverValue.setValue(contract.getCounterpartyId());
		}
		
		// 显示该payment的附件
		attachmentTable.setPageLength(attachmentTable.getItemIds().size());
		loiEventFileContainer.removeAllItems();
		// 查询该合同的附件
		List<ContractEventFile> list = contractEventFileService.findByEventLinkTypeAndEventLinkId("LOI",
				loi.getId());
		contractEventFileList.addAll(list);
		loiEventFileContainer.addAll(contractEventFileList);
		
		download();
		loiv.initData(loi);
	}
	private void initUI() {
		setModal(true);
		center();

		Panel panel = new Panel();
		setContent(panel);
		panel.addStyleName("erp-p-0 erp-nobackground erp-noshadow erp-noborder");
		setCaption(StringConstants.LOI_INFO);
		
		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.setSpacing(true);
		mainLayout.setMargin(true);
		panel.setContent(mainLayout);
		
		ERPPanel basicInfoPanel = new ERPPanel();
		mainLayout.addComponent(basicInfoPanel);
		mainLayout.setExpandRatio(basicInfoPanel, 1.0f);
		
		// 输入组件
		GridLayout gridLayout = buildGridLayout();

		basicInfoPanel.addBodyContent(gridLayout);
		
		// 附件上传主布局
		VerticalLayout attachmentLayout = new VerticalLayout();
		attachmentLayout.setSpacing(true);

		Label name = new Label(StringConstants.Attachment_upload);

		FtpFileReceiver receiver = new FtpFileReceiver();

		upload = new Upload(null, receiver);
		upload.addStyleName("erp-primary");

		/**
		 * 文件表格展示
		*/
		attachmentTable = new Table();
		attachmentTable.addStyleName("erp-table erp-table-striped");
		attachmentTable.setWidth("100%");
		attachmentTable.setPageLength(3);								

		// 配置文件列表
		loiEventFileContainer = new BeanItemContainer<ContractEventFile>(ContractEventFile.class);
		attachmentTable.setContainerDataSource(loiEventFileContainer);
		attachmentTable.setColumnHeader("fileName", StringConstants.FILE_NAME);
		attachmentTable.setColumnHeader("attachmentType", StringConstants.Attachment_Type);
		attachmentTable.setColumnHeader("upLoadUser", StringConstants.UpLoad_User);
		attachmentTable.setColumnHeader("uploadTime", StringConstants.File_Upload_Time);
		attachmentTable.setColumnHeader("action", StringConstants.ACTION);

		// 文件列表
		attachmentTable.addGeneratedColumn("upLoadUser", new ColumnGenerator() {
			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				ContractEventFile contractEventFile = (ContractEventFile) itemId;
				if (contractEventFile.getUpLoadUser() == null)
					return null;
				else
					return new Label(contractEventFile.getUpLoadUser().getUserid());
			}
		});
		
		// 附件类型
		attachmentTable.addGeneratedColumn("attachmentType", new ColumnGenerator() {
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
				typeBox.setEnabled(false);
				// 如果数据库该附件类型已存入，则取出
				typeBox.setValue(contractEventFile.getAttachmentType());
				return typeBox;

			}
		});
		
		SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
		attachmentTable.addGeneratedColumn("uploadTime", new ColumnGenerator() {
			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				ContractEventFile contractEventFile = (ContractEventFile) itemId;
				if (contractEventFile.getUploadTime() == null)
					return null;
				else
					return new Label(sdf.format(contractEventFile.getUploadTime()));
			}
		});
		
		attachmentTable.addGeneratedColumn("action", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				ContractEventFile contractEventFile = (ContractEventFile) itemId;
				HorizontalLayout operationLayout = new HorizontalLayout();
				// Download Button
				Button downloadButton = new Button(FontAwesome.DOWNLOAD);
				String oldname = contractEventFile.getFileName();
				String newName = contractEventFile.getFileLocation();

				FileDownloader fileDownloader = null;
				// 考虑到暂时可能还没有保存到FTP以及数据库中，所以先判断
				if (contractEventFile.getId() == null) { // 未存到FTP及数据库
					fileDownloader = new FileDownloader(new StreamResource(new StreamResource.StreamSource() {
						@Override
						public InputStream getStream() {
							return new ByteArrayInputStream(contractEventFileMap.get(contractEventFile));
						}
					}, oldname));
				} else { // 未存到FTP及数据库
					fileDownloader = new FileDownloader(
						new StreamResource(context.getBean(FtpSource.class, newName), oldname));
				}

				fileDownloader.extend(downloadButton);

				operationLayout.addComponents(downloadButton);
				
				return operationLayout;
			}
		});

		attachmentTable.setVisibleColumns("fileName", "attachmentType","upLoadUser", "uploadTime", "action");

		attachmentLayout.addComponents(name,  attachmentTable);

		mainLayout.addComponent(attachmentLayout);
		
		// 下载按钮
		HorizontalLayout actionLayout = new HorizontalLayout();
		mainLayout.addComponents(actionLayout);
		mainLayout.setComponentAlignment(actionLayout, Alignment.MIDDLE_CENTER);
		
		actionLayout.addStyleName("erp-mb-15 erp-mr-5");

		downloadFile = new Button(StringConstants.DOWNLOAD);
		actionLayout.addComponents(downloadFile);
		
		downloadFile.addStyleName("erp-btn erp-primary");
		//ConfirmLoiView loiv = new ConfirmLoiView();
		setContent(loiv);
	}
//
//	@Autowired
//	private ItemService itemService;
//	@Autowired
//	private CompanyService companyService;
//	@Autowired
//	private LoiService loiService;
//	@Autowired
//	private ContractShipmentEventService contractShipmentEventService;
//	@Autowired
//	private ContractresourceService contractresourceService;
//	@Autowired
//	private DisportDeclarationService disportDeclarationService;
//	@Autowired
//	private BLDDMappingService blDDMappingService;
//	@Autowired
//	private LCResourceService lcResourceService;
//	@Autowired
//	private RepositoryService repositoryService;
//	@Autowired
//	private FormService formService;
//
//	private ComboBox resourceValue;
//	private Label vesselValue;
//	private Label brandValue;
//	private Label blAmountValue;
//	private Label blDateValue;
//	private ComboBox importDeliverValue;
//	private ComboBox issuerValue;
//	private ComboBox importIssuerValue;
//	private Label agentValue;
//	private ComboBox disportValue;
//	private Label agentNominationValue;
//	private Label vesselMovementValue;
//	private Label lcStatusValue;
//	private Label counterPartyValue;
//	private Label lcCounterPartyValue;
//	private ComboBox deliverValue;
//	private TextField remarkValue;
//	private BeanItemContainer<Contractresource> resourceContainer;
//	private BeanItemContainer<Company> deliverContainer;
//	private BeanItemContainer<Port> portContainer;
//	private Loi loi;
//	private Contract contract;
//	
//	private Table attachmentTable;
//	private Upload upload;
//	private BeanItemContainer<ContractEventFile> loiEventFileContainer;
//	private Set<ContractEventFile> contractEventFileList = new HashSet<ContractEventFile>();
//	private Map<ContractEventFile, byte[]> contractEventFileMap = new HashMap<>();
//	private FtpHelper ftpSource;
//	@Autowired
//	private ContractEventFileService contractEventFileService;
//	
//	@Autowired
//	private ApplicationContext context;
//
//	@PostConstruct
//	private void init() {
//		initUI();
//	}
//
//	public void initData(Loi loi) {
//		this.loi = loi;
//		this.contract = loi.getContract();
//		
//		List<Contractresource> ContractresourceList = contractresourceService.findByContract(contract);
//		resourceContainer.removeAllItems();
//		resourceContainer.addAll(ContractresourceList);
//		
//		Company psu = new Company();
//		psu.setId(ItemConstants.COMPANY_PSU);
//		
//		resourceValue.setValue(loi.getResource());
//		disportValue.setValue(loi.getDisport());
//		if(loi.getRemark()!=null){
//			remarkValue.setValue(loi.getRemark());
//		}else{
//			remarkValue.setValue("");
//		}
//		
//		
//		if(loi.getDeliver()!=null){
//			deliverValue.setValue(loi.getDeliver());
//		}else{
//			deliverValue.setValue(psu);
//		}
//		
//		if(loi.getImportIssuer()!=null){
//			importIssuerValue.setValue(loi.getImportIssuer());
//		}else{
//			importIssuerValue.setValue(psu);
//		}
//		
//		if(loi.getIssuer()!=null){
//			issuerValue.setValue(loi.getIssuer());
//		}else{
//			
//		}
//		
//		if(loi.getImportDeliver()!=null){
//			importDeliverValue.setValue(loi.getImportDeliver());
//		}else{
//			importDeliverValue.setValue(contract.getCounterpartyId());
//		}
//		
//		// 显示该payment的附件
//		attachmentTable.setPageLength(attachmentTable.getItemIds().size());
//		loiEventFileContainer.removeAllItems();
//		// 查询该合同的附件
//		List<ContractEventFile> list = contractEventFileService.findByEventLinkTypeAndEventLinkId("LOI",
//				loi.getId());
//		contractEventFileList.addAll(list);
//		loiEventFileContainer.addAll(contractEventFileList);
//	}
//	
//	private void initUI() {
//		setModal(true);
//		center();
//
//		Panel panel = new Panel();
//		setContent(panel);
//		panel.addStyleName("erp-p-0 erp-nobackground erp-noshadow erp-noborder");
//		setCaption(StringConstants.LOI_INFO);
//		
//		VerticalLayout mainLayout = new VerticalLayout();
//		mainLayout.setSpacing(true);
//		mainLayout.setMargin(true);
//		panel.setContent(mainLayout);
//		
//		ERPPanel basicInfoPanel = new ERPPanel();
//		mainLayout.addComponent(basicInfoPanel);
//		mainLayout.setExpandRatio(basicInfoPanel, 1.0f);
//		
//		// 输入组件
//		GridLayout gridLayout = buildGridLayout();
//
//		basicInfoPanel.addBodyContent(gridLayout);
//		
//		// 附件上传主布局
//		VerticalLayout attachmentLayout = new VerticalLayout();
//		attachmentLayout.setSpacing(true);
//
//		Label name = new Label(StringConstants.Attachment_upload);
//
//		FtpFileReceiver receiver = new FtpFileReceiver();
//
//		upload = new Upload(null, receiver);
//		upload.addStyleName("erp-primary");
//
//		/**
//		 * 文件表格展示
//		*/
//		attachmentTable = new Table();
//		attachmentTable.addStyleName("erp-table erp-table-striped");
//		attachmentTable.setWidth("100%");
//		attachmentTable.setPageLength(3);								
//
//		// 配置文件列表
//		loiEventFileContainer = new BeanItemContainer<ContractEventFile>(ContractEventFile.class);
//		attachmentTable.setContainerDataSource(loiEventFileContainer);
//		attachmentTable.setColumnHeader("fileName", StringConstants.FILE_NAME);
//		attachmentTable.setColumnHeader("attachmentType", StringConstants.Attachment_Type);
//		attachmentTable.setColumnHeader("upLoadUser", StringConstants.UpLoad_User);
//		attachmentTable.setColumnHeader("uploadTime", StringConstants.File_Upload_Time);
//		attachmentTable.setColumnHeader("action", StringConstants.ACTION);
//
//		// 文件列表
//		attachmentTable.addGeneratedColumn("upLoadUser", new ColumnGenerator() {
//			@Override
//			public Object generateCell(Table source, Object itemId, Object columnId) {
//				ContractEventFile contractEventFile = (ContractEventFile) itemId;
//				if (contractEventFile.getUpLoadUser() == null)
//					return null;
//				else
//					return new Label(contractEventFile.getUpLoadUser().getUserid());
//			}
//		});
//		
//		// 附件类型
//		attachmentTable.addGeneratedColumn("attachmentType", new ColumnGenerator() {
//			@Override
//			public Object generateCell(Table source, Object itemId, Object columnId) {
//				ContractEventFile contractEventFile = (ContractEventFile) itemId;
//				BeanItemContainer<Item> itemContainer = new BeanItemContainer<Item>(Item.class);
//				itemContainer.addAll(updateTable());
//				// 合同类型的下拉框
//				ComboBox typeBox = new ComboBox();
//				typeBox.setContainerDataSource(itemContainer);
//				typeBox.setItemCaptionMode(ItemCaptionMode.PROPERTY);
//				typeBox.setItemCaptionPropertyId("name");
//				typeBox.setEnabled(false);
//				// 如果数据库该附件类型已存入，则取出
//				typeBox.setValue(contractEventFile.getAttachmentType());
//				return typeBox;
//
//			}
//		});
//		
//		SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
//		attachmentTable.addGeneratedColumn("uploadTime", new ColumnGenerator() {
//			@Override
//			public Object generateCell(Table source, Object itemId, Object columnId) {
//				ContractEventFile contractEventFile = (ContractEventFile) itemId;
//				if (contractEventFile.getUploadTime() == null)
//					return null;
//				else
//					return new Label(sdf.format(contractEventFile.getUploadTime()));
//			}
//		});
//		
//		attachmentTable.addGeneratedColumn("action", new ColumnGenerator() {
//			@Override
//			public Object generateCell(final Table source, final Object itemId, Object columnId) {
//				ContractEventFile contractEventFile = (ContractEventFile) itemId;
//				HorizontalLayout operationLayout = new HorizontalLayout();
//				// Download Button
//				Button downloadButton = new Button(FontAwesome.DOWNLOAD);
//				String oldname = contractEventFile.getFileName();
//				String newName = contractEventFile.getFileLocation();
//
//				FileDownloader fileDownloader = null;
//				// 考虑到暂时可能还没有保存到FTP以及数据库中，所以先判断
//				if (contractEventFile.getId() == null) { // 未存到FTP及数据库
//					fileDownloader = new FileDownloader(new StreamResource(new StreamResource.StreamSource() {
//						@Override
//						public InputStream getStream() {
//							return new ByteArrayInputStream(contractEventFileMap.get(contractEventFile));
//						}
//					}, oldname));
//				} else { // 未存到FTP及数据库
//					fileDownloader = new FileDownloader(
//						new StreamResource(context.getBean(FtpSource.class, newName), oldname));
//				}
//
//				fileDownloader.extend(downloadButton);
//
//				operationLayout.addComponents(downloadButton);
//				
//				return operationLayout;
//			}
//		});
//
//		attachmentTable.setVisibleColumns("fileName", "attachmentType","upLoadUser", "uploadTime", "action");
//
//		attachmentLayout.addComponents(name,  attachmentTable);
//			
//
//		mainLayout.addComponent(attachmentLayout);
//	}
//
//	private GridLayout buildGridLayout() {
//		// 表单布局
//		GridLayout gridLayout = new GridLayout(6, 7);
//		gridLayout.setSpacing(true);
//		gridLayout.addStyleName("erp-form-view");
//		gridLayout.setWidth("100%");
//		// 编号
//		Label resourceLabel = new Label(StringConstants.RESOURCE_REF);
//		resourceLabel.addStyleName("erp-form-label");
//		gridLayout.addComponent(resourceLabel, 0, 0);
//
//		resourceValue = new ComboBox();
//		resourceContainer = new BeanItemContainer<Contractresource>(Contractresource.class);
//		resourceValue.setContainerDataSource(resourceContainer);
//		resourceValue.setItemCaptionMode(ItemCaptionMode.PROPERTY);
//		resourceValue.setItemCaptionPropertyId("resourceRef");
//		resourceValue.setRequired(true);
//		resourceValue.setRequiredError("Resource Ref can not be null.");
//		resourceValue.setNullSelectionAllowed(false);
//		resourceValue.setEnabled(false);
//		gridLayout.addComponent(resourceValue, 1, 0);
//		
//		resourceValue.addValueChangeListener(e -> {
//			if(resourceValue.getValue()!=null){
//				disportValue.removeAllItems();
//				List<DisportDeclaration> ddList = disportDeclarationService.findByResourceCounterpartyResource((Contractresource)resourceValue.getValue());
//				List<Port> portList = new Vector();
//				for(DisportDeclaration dd:ddList){
//					if(!portList.contains(dd.getPort())){
//						portList.add(dd.getPort());
//					}
//				}
//				portContainer.addAll(portList);
//				
//				brandValue.setValue(((Contractresource)resourceValue.getValue()).getCommodity().getName());
//				
//				Item vnEvent = new Item();
//				vnEvent.setId(ItemConstants.ITEM_VESSEL_NOMINATION);
//				List<ContractShipmentEvent> mvList = contractShipmentEventService.findByContractresourceAndEventId((Contractresource) resourceValue.getValue(), vnEvent);
//				if(mvList.size() > 0 && mvList.get(0).getVessel()!=null){
//					vesselValue.setValue(mvList.get(0).getVessel().getName());
//				}else{
//					vesselValue.setValue("");
//				}
//				
//			}else{
//				portContainer.removeAllItems();
//			}
//		});
//
//		// 船名
//		Label vesselLabel = new Label(StringConstants.Vessel);
//		vesselLabel.addStyleName("erp-form-label");
//		gridLayout.addComponent(vesselLabel, 2, 0);
//		
//		vesselValue = new Label();	
//		gridLayout.addComponent(vesselValue, 3, 0);
//		
//		//品名
//		Label comodityLabel = new Label(StringConstants.Brand);
//		comodityLabel.addStyleName("erp-form-label");
//		gridLayout.addComponent(comodityLabel, 4, 0);
//		
//		brandValue = new Label();
//		gridLayout.addComponent(brandValue, 5, 0);
//		
//		//提单日
//		Label blDateLabel = new Label(StringConstants.BL_Date);
//		blDateLabel.addStyleName("erp-form-label");
//		gridLayout.addComponent(blDateLabel, 2, 1);
//		
//		blDateValue = new Label();
//		gridLayout.addComponent(blDateValue, 3, 1);
//		
//		//卸港
//		Label disportLabel = new Label(StringConstants.Port_of_Discharge);
//		disportLabel.addStyleName("erp-form-label");
//		gridLayout.addComponent(disportLabel, 0, 1);
//		
//		disportValue = new ComboBox();
//		portContainer = new BeanItemContainer<Port>(Port.class);
//		disportValue.setContainerDataSource(portContainer);
//		disportValue.setItemCaptionMode(ItemCaptionMode.PROPERTY);
//		disportValue.setItemCaptionPropertyId("name");
//		disportValue.setRequired(true);
//		disportValue.setRequiredError("Discharge Port can not be null.");
//		disportValue.setNullSelectionAllowed(false);	
//		disportValue.setEnabled(false);
//		gridLayout.addComponent(disportValue, 1, 1);
//		
//		disportValue.addValueChangeListener(e -> {
//			SimpleDateFormat sdf=new SimpleDateFormat("yyyy-MM-dd");
//			DecimalFormat decimalFormat=new DecimalFormat("#,###.00");
//			blDateValue.setValue("");
//			blAmountValue.setValue("");
//			lcStatusValue.setValue("");
//			Contractresource resource = (Contractresource)resourceValue.getValue();
//			String blAmount = "";
//			Port disport = (Port) disportValue.getValue();
//			List<DisportDeclaration> ddList = disportDeclarationService.findByResourceCounterpartyResourceAndPortName(resource, disport.getName());
//			for(DisportDeclaration dd:ddList){
//				List<BLDDMapping> blddList = blDDMappingService.findByDisportDeclaration(dd);
//				for(BLDDMapping bldd:blddList){
//					Ladingbill bl = bldd.getBl();
//					if(bl!=null){
//						blDateValue.setValue(sdf.format(bl.getIssueDate()));
//						
//						Contract sellContract = bldd.getDisportDeclaration().getResource().getContract();
//						issuerValue.setValue(sellContract.getCounterpartyId());
//						counterPartyValue.setValue(sellContract.getCounterpartyId().getCompanyName());
//						lcCounterPartyValue.setValue(sellContract.getShipCounterpartyId().getCompanyName());
//						deliverValue.setValue(sellContract.getCounterpartyId().getCompanyName());
//						
//						List<LcResourceMapping> lcResourceMappings = lcResourceService.findByResource(bldd.getDisportDeclaration().getResource());
//						
//						for(LcResourceMapping lcMap:lcResourceMappings){
//							if(lcMap.getLetterofcredit().getStatus().getId()!=ItemConstants.ITEM_LC_BANK_Cancel &&
//									lcMap.getLetterofcredit().getStatus().getId()!=ItemConstants.ITEM_LC_BANK_REJECT){
//								lcStatusValue.setValue(lcMap.getLetterofcredit().getStatus().getName());
//							}
//						}
//					}
//					blAmount = blAmount + decimalFormat.format(bldd.getAmount()) + "/";
//				}
//				if(blAmount.length()>1){
//					blAmount = blAmount.substring(0, blAmount.length()-1);
//				}
//				if(dd.getDisportAgent()!=null){
//					agentValue.setValue(dd.getDisportAgent().getCompanyNameCn());
//				}else{
//					agentValue.setValue(null);
//				}
//				if(dd.getAgentNominator()!=null){
//					agentNominationValue.setValue(dd.getAgentNominator().getCompanyName());
//				}else{
//					agentNominationValue.setValue(null);
//				}
//				blAmountValue.setValue(blAmount);
//			}
//			
//			Item movementEvent = new Item();
//			movementEvent.setId(ItemConstants.ITEM_VESSEL_MOVEMENT);
//			List<ContractShipmentEvent> mvList = contractShipmentEventService.findByContractresourceAndEventId(resource, movementEvent);
//			if(mvList.size() > 0){
//				vesselMovementValue.setValue(mvList.get(0).getDetail()+" "+sdf.format(mvList.get(0).getEventTime()));
//			}else{
//				vesselMovementValue.setValue("");
//			}
//			
//		});
//		
//		//提单量
//		Label blAmountLabel = new Label(StringConstants.BL_Amount);
//		blAmountLabel.addStyleName("erp-form-label");
//		gridLayout.addComponent(blAmountLabel, 4, 1);
//		
//		blAmountValue = new Label();
//		gridLayout.addComponent(blAmountValue, 5, 1);
//		
//		// 代理
//		Label agentLabel = new Label(StringConstants.Agent);
//		agentLabel.addStyleName("erp-form-label");
//		gridLayout.addComponent(agentLabel, 0, 2);
//		
//		agentValue = new Label();
//		gridLayout.addComponent(agentValue, 1,2);
//
//		//代理提名
//		Label agentNominationLabel = new Label(StringConstants.Agent_Nominator);
//		agentNominationLabel.addStyleName("erp-form-label");
//		gridLayout.addComponent(agentNominationLabel, 2, 2);
//		
//		agentNominationValue = new Label();
//		gridLayout.addComponent(agentNominationValue, 3, 2);
//		
//		//船动态
//		Label vesselMovementLabel = new Label(StringConstants.Vessel_Movement);
//		vesselMovementLabel.addStyleName("erp-form-label");
//		gridLayout.addComponent(vesselMovementLabel, 4, 2);
//		
//		vesselMovementValue = new Label();
//		gridLayout.addComponent(vesselMovementValue, 5, 2);
//		
//		//合同方
//		Label counterPartyLabel = new Label(StringConstants.COUNTER_PARTY);
//		counterPartyLabel.addStyleName("erp-form-label");
//		gridLayout.addComponent(counterPartyLabel, 0, 3);
//		
//		counterPartyValue = new Label();	
//		gridLayout.addComponent(counterPartyValue, 1, 3);
//
//		//开证方
//		Label lcCounterPartyLabel = new Label(StringConstants.LC_ISSUER);
//		lcCounterPartyLabel.addStyleName("erp-form-label");
//		gridLayout.addComponent(lcCounterPartyLabel, 2, 3);
//		
//		lcCounterPartyValue = new Label();	
//		gridLayout.addComponent(lcCounterPartyValue, 3, 3);
//		
//		//开证状态
//		Label lcStatusLabel = new Label(StringConstants.LC_Status);
//		lcStatusLabel.addStyleName("erp-form-label");
//		gridLayout.addComponent(lcStatusLabel, 4, 3);
//		
//		lcStatusValue = new Label();
//		gridLayout.addComponent(lcStatusValue, 5, 3);
//
//		// 下家签发
//		Label deliverLabel = new Label(StringConstants.Export_Deliver);
//		deliverLabel.addStyleName("erp-form-label");
//		gridLayout.addComponent(deliverLabel, 0, 4);
//
//		deliverContainer = new BeanItemContainer<Company>(Company.class);
//		deliverContainer.removeAllItems();
//		List<Company> AdvisingTradeValueList = companyService.findByCompanyTypeId(ItemConstants.ITEM_COMMERCIAL_TRADER);
//		deliverContainer.addAll(AdvisingTradeValueList);
//		deliverValue = new ComboBox();
//		deliverValue.setEnabled(false);
//		deliverValue.setContainerDataSource(deliverContainer);
//		deliverValue.setItemCaptionMode(ItemCaptionMode.PROPERTY);
//		deliverValue.setItemCaptionPropertyId("companyCode");
//		deliverValue.setNullSelectionAllowed(false);
//		gridLayout.addComponent(deliverValue, 1, 4);
//		
//		// 下家接受
//		Label issuerLabel = new Label(StringConstants.Export_Issuer);
//		issuerLabel.addStyleName("erp-form-label");
//		gridLayout.addComponent(issuerLabel, 2, 4);
//
//		issuerValue = new ComboBox();
//		issuerValue.setEnabled(false);
//		issuerValue.setContainerDataSource(deliverContainer);
//		issuerValue.setItemCaptionMode(ItemCaptionMode.PROPERTY);
//		issuerValue.setItemCaptionPropertyId("companyCode");
//		issuerValue.setNullSelectionAllowed(false);
//		gridLayout.addComponent(issuerValue, 3, 4);
//		
//		// 下家签发
//		Label importDeliverLabel = new Label(StringConstants.Import_Deliver);
//		importDeliverLabel.addStyleName("erp-form-label");
//		gridLayout.addComponent(importDeliverLabel, 0, 5);
//
//		importDeliverValue = new ComboBox();
//		importDeliverValue.setEnabled(false);
//		importDeliverValue.setContainerDataSource(deliverContainer);
//		importDeliverValue.setItemCaptionMode(ItemCaptionMode.PROPERTY);
//		importDeliverValue.setItemCaptionPropertyId("companyCode");
//		importDeliverValue.setNullSelectionAllowed(false);
//		gridLayout.addComponent(importDeliverValue, 1, 5);
//		
//		// 下家接受
//		Label importIssuerLabel = new Label(StringConstants.Import_Issuer);
//		importIssuerLabel.addStyleName("erp-form-label");
//		gridLayout.addComponent(importIssuerLabel, 2, 5);
//
//		importIssuerValue = new ComboBox();
//		importIssuerValue.setEnabled(false);
//		importIssuerValue.setContainerDataSource(deliverContainer);
//		importIssuerValue.setItemCaptionMode(ItemCaptionMode.PROPERTY);
//		importIssuerValue.setItemCaptionPropertyId("companyCode");
//		importIssuerValue.setNullSelectionAllowed(false);
//		gridLayout.addComponent(importIssuerValue, 3, 5);
//
//		// 状态
//		Label remarkLabel = new Label(StringConstants.Remark);
//		importIssuerLabel.addStyleName("erp-form-label");
//		gridLayout.addComponent(remarkLabel, 0, 6);
//
//		remarkValue = new TextField();
//		remarkValue.setWidth("80%");
//		remarkValue.setEnabled(false);
//		gridLayout.addComponent(remarkValue, 1,6,5,6);
//
//		return gridLayout;
//	}
//	
//	private List<Item> updateTable() {
//		List<Item> typeList = new ArrayList<Item>();
//		List<Item> list = itemService.findByGroup(ItemConstants.GROUP_ATTACHMENT_TYPE);
//		for (Item item : list) {
//			if (item.getId() == ItemConstants.ITWM_Export_LOI
//					|| item.getId() == ItemConstants.ITWM_Import_LOI
//					|| item.getId() == ItemConstants.ITWM_Import_LOI_Draft) {
//				typeList.add(item);
//			}
//		}
//		return typeList;
//	}

	private GridLayout buildGridLayout() {
		// 表单布局
		GridLayout gridLayout = new GridLayout(6, 7);
		gridLayout.setSpacing(true);
		gridLayout.addStyleName("erp-form-view");
		gridLayout.setWidth("100%");
		// 编号
		Label resourceLabel = new Label(StringConstants.RESOURCE_REF);
		resourceLabel.addStyleName("erp-form-label");
		gridLayout.addComponent(resourceLabel, 0, 0);

		resourceValue = new ComboBox();
		resourceContainer = new BeanItemContainer<Contractresource>(Contractresource.class);
		resourceValue.setContainerDataSource(resourceContainer);
		resourceValue.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		resourceValue.setItemCaptionPropertyId("resourceRef");
		resourceValue.setRequired(true);
		resourceValue.setRequiredError("Resource Ref can not be null.");
		resourceValue.setNullSelectionAllowed(false);
		resourceValue.setEnabled(false);
		gridLayout.addComponent(resourceValue, 1, 0);
		
		resourceValue.addValueChangeListener(e -> {
			if(resourceValue.getValue()!=null){
				disportValue.removeAllItems();
				List<DisportDeclaration> ddList = disportDeclarationService.findByResourceCounterpartyResource((Contractresource)resourceValue.getValue());
				List<Port> portList = new Vector();
				for(DisportDeclaration dd:ddList){
					if(!portList.contains(dd.getPort())){
						portList.add(dd.getPort());
					}
				}
				portContainer.addAll(portList);
				
				brandValue.setValue(((Contractresource)resourceValue.getValue()).getCommodity().getName());
				
				Item vnEvent = new Item();
				vnEvent.setId(ItemConstants.ITEM_VESSEL_NOMINATION);
				List<ContractShipmentEvent> mvList = contractShipmentEventService.findByContractresourceAndEventId((Contractresource) resourceValue.getValue(), vnEvent);
				if(mvList.size() > 0 && mvList.get(0).getVessel()!=null){
					vesselValue.setValue(mvList.get(0).getVessel().getName());
				}else{
					vesselValue.setValue("");
				}
				
			}else{
				portContainer.removeAllItems();
			}
		});

		// 船名
		Label vesselLabel = new Label(StringConstants.Vessel);
		vesselLabel.addStyleName("erp-form-label");
		gridLayout.addComponent(vesselLabel, 2, 0);
		
		vesselValue = new Label();	
		gridLayout.addComponent(vesselValue, 3, 0);
		
		//品名
		Label comodityLabel = new Label(StringConstants.Brand);
		comodityLabel.addStyleName("erp-form-label");
		gridLayout.addComponent(comodityLabel, 4, 0);
		
		brandValue = new Label();
		gridLayout.addComponent(brandValue, 5, 0);
		
		//提单日
		Label blDateLabel = new Label(StringConstants.BL_Date);
		blDateLabel.addStyleName("erp-form-label");
		gridLayout.addComponent(blDateLabel, 2, 1);
		
		blDateValue = new Label();
		gridLayout.addComponent(blDateValue, 3, 1);
		
		//卸港
		Label disportLabel = new Label(StringConstants.Port_of_Discharge);
		disportLabel.addStyleName("erp-form-label");
		gridLayout.addComponent(disportLabel, 0, 1);
		
		disportValue = new ComboBox();
		portContainer = new BeanItemContainer<Port>(Port.class);
		disportValue.setContainerDataSource(portContainer);
		disportValue.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		disportValue.setItemCaptionPropertyId("name");
		disportValue.setRequired(true);
		disportValue.setRequiredError("Discharge Port can not be null.");
		disportValue.setNullSelectionAllowed(false);	
		disportValue.setEnabled(false);
		gridLayout.addComponent(disportValue, 1, 1);
		
		disportValue.addValueChangeListener(e -> {
			SimpleDateFormat sdf=new SimpleDateFormat("yyyy-MM-dd");
			DecimalFormat decimalFormat=new DecimalFormat("#,###.00");
			blDateValue.setValue("");
			blAmountValue.setValue("");
			lcStatusValue.setValue("");
			Contractresource resource = (Contractresource)resourceValue.getValue();
			String blAmount = "";
			Port disport = (Port) disportValue.getValue();
			List<DisportDeclaration> ddList = disportDeclarationService.findByResourceCounterpartyResourceAndPortName(resource, disport.getName());
			for(DisportDeclaration dd:ddList){
				List<BLDDMapping> blddList = blDDMappingService.findByDisportDeclaration(dd);
				for(BLDDMapping bldd:blddList){
					Ladingbill bl = bldd.getBl();
					if(bl!=null){
						blDateValue.setValue(sdf.format(bl.getIssueDate()));
						
						Contract sellContract = bldd.getDisportDeclaration().getResource().getContract();
						issuerValue.setValue(sellContract.getCounterpartyId());
						counterPartyValue.setValue(sellContract.getCounterpartyId().getCompanyName());
						lcCounterPartyValue.setValue(sellContract.getShipCounterpartyId().getCompanyName());
						deliverValue.setValue(sellContract.getCounterpartyId().getCompanyName());
						
						List<LcResourceMapping> lcResourceMappings = lcResourceService.findByResource(bldd.getDisportDeclaration().getResource());
						
						for(LcResourceMapping lcMap:lcResourceMappings){
							if(lcMap.getLetterofcredit().getStatus().getId()!=ItemConstants.ITEM_LC_BANK_Cancel &&
									lcMap.getLetterofcredit().getStatus().getId()!=ItemConstants.ITEM_LC_BANK_REJECT){
								lcStatusValue.setValue(lcMap.getLetterofcredit().getStatus().getName());
							}
						}
					}
					blAmount = blAmount + decimalFormat.format(bldd.getAmount()) + "/";
				}
				if(blAmount.length()>1){
					blAmount = blAmount.substring(0, blAmount.length()-1);
				}
				if(dd.getDisportAgent()!=null){
					agentValue.setValue(dd.getDisportAgent().getCompanyNameCn());
				}else{
					agentValue.setValue(null);
				}
				if(dd.getAgentNominator()!=null){
					agentNominationValue.setValue(dd.getAgentNominator().getCompanyName());
				}else{
					agentNominationValue.setValue(null);
				}
				blAmountValue.setValue(blAmount);
			}
			
			Item movementEvent = new Item();
			movementEvent.setId(ItemConstants.ITEM_VESSEL_MOVEMENT);
			List<ContractShipmentEvent> mvList = contractShipmentEventService.findByContractresourceAndEventId(resource, movementEvent);
			if(mvList.size() > 0){
				vesselMovementValue.setValue(mvList.get(0).getDetail()+" "+sdf.format(mvList.get(0).getEventTime()));
			}else{
				vesselMovementValue.setValue("");
			}
			
		});
		
		//提单量
		Label blAmountLabel = new Label(StringConstants.BL_Amount);
		blAmountLabel.addStyleName("erp-form-label");
		gridLayout.addComponent(blAmountLabel, 4, 1);
		
		blAmountValue = new Label();
		gridLayout.addComponent(blAmountValue, 5, 1);
		
		// 代理
		Label agentLabel = new Label(StringConstants.Agent);
		agentLabel.addStyleName("erp-form-label");
		gridLayout.addComponent(agentLabel, 0, 2);
		
		agentValue = new Label();
		gridLayout.addComponent(agentValue, 1,2);

		//代理提名
		Label agentNominationLabel = new Label(StringConstants.Agent_Nominator);
		agentNominationLabel.addStyleName("erp-form-label");
		gridLayout.addComponent(agentNominationLabel, 2, 2);
		
		agentNominationValue = new Label();
		gridLayout.addComponent(agentNominationValue, 3, 2);
		
		//船动态
		Label vesselMovementLabel = new Label(StringConstants.Vessel_Movement);
		vesselMovementLabel.addStyleName("erp-form-label");
		gridLayout.addComponent(vesselMovementLabel, 4, 2);
		
		vesselMovementValue = new Label();
		gridLayout.addComponent(vesselMovementValue, 5, 2);
		
		//合同方
		Label counterPartyLabel = new Label(StringConstants.COUNTER_PARTY);
		counterPartyLabel.addStyleName("erp-form-label");
		gridLayout.addComponent(counterPartyLabel, 0, 3);
		
		counterPartyValue = new Label();	
		gridLayout.addComponent(counterPartyValue, 1, 3);

		//开证方
		Label lcCounterPartyLabel = new Label(StringConstants.LC_ISSUER);
		lcCounterPartyLabel.addStyleName("erp-form-label");
		gridLayout.addComponent(lcCounterPartyLabel, 2, 3);
		
		lcCounterPartyValue = new Label();	
		gridLayout.addComponent(lcCounterPartyValue, 3, 3);
		
		//开证状态
		Label lcStatusLabel = new Label(StringConstants.LC_Status);
		lcStatusLabel.addStyleName("erp-form-label");
		gridLayout.addComponent(lcStatusLabel, 4, 3);
		
		lcStatusValue = new Label();
		gridLayout.addComponent(lcStatusValue, 5, 3);

		// 下家签发
		Label deliverLabel = new Label(StringConstants.Export_Deliver);
		deliverLabel.addStyleName("erp-form-label");
		gridLayout.addComponent(deliverLabel, 0, 4);

		deliverContainer = new BeanItemContainer<Company>(Company.class);
		deliverContainer.removeAllItems();
		List<Company> AdvisingTradeValueList = companyService.findByCompanyTypeId(ItemConstants.ITEM_COMMERCIAL_TRADER);
		deliverContainer.addAll(AdvisingTradeValueList);
		deliverValue = new ComboBox();
		deliverValue.setEnabled(false);
		deliverValue.setContainerDataSource(deliverContainer);
		deliverValue.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		deliverValue.setItemCaptionPropertyId("companyCode");
		deliverValue.setNullSelectionAllowed(false);
		gridLayout.addComponent(deliverValue, 1, 4);
		
		// 下家接受
		Label issuerLabel = new Label(StringConstants.Export_Issuer);
		issuerLabel.addStyleName("erp-form-label");
		gridLayout.addComponent(issuerLabel, 2, 4);

		issuerValue = new ComboBox();
		issuerValue.setEnabled(false);
		issuerValue.setContainerDataSource(deliverContainer);
		issuerValue.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		issuerValue.setItemCaptionPropertyId("companyCode");
		issuerValue.setNullSelectionAllowed(false);
		gridLayout.addComponent(issuerValue, 3, 4);
		
		// 下家签发
		Label importDeliverLabel = new Label(StringConstants.Import_Deliver);
		importDeliverLabel.addStyleName("erp-form-label");
		gridLayout.addComponent(importDeliverLabel, 0, 5);

		importDeliverValue = new ComboBox();
		importDeliverValue.setEnabled(false);
		importDeliverValue.setContainerDataSource(deliverContainer);
		importDeliverValue.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		importDeliverValue.setItemCaptionPropertyId("companyCode");
		importDeliverValue.setNullSelectionAllowed(false);
		gridLayout.addComponent(importDeliverValue, 1, 5);
		
		// 下家接受
		Label importIssuerLabel = new Label(StringConstants.Import_Issuer);
		importIssuerLabel.addStyleName("erp-form-label");
		gridLayout.addComponent(importIssuerLabel, 2, 5);

		importIssuerValue = new ComboBox();
		importIssuerValue.setEnabled(false);
		importIssuerValue.setContainerDataSource(deliverContainer);
		importIssuerValue.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		importIssuerValue.setItemCaptionPropertyId("companyCode");
		importIssuerValue.setNullSelectionAllowed(false);
		gridLayout.addComponent(importIssuerValue, 3, 5);

		// 状态
		Label remarkLabel = new Label(StringConstants.Remark);
		importIssuerLabel.addStyleName("erp-form-label");
		gridLayout.addComponent(remarkLabel, 0, 6);

		remarkValue = new TextField();
		remarkValue.setWidth("80%");
		remarkValue.setEnabled(false);
		gridLayout.addComponent(remarkValue, 1,6,5,6);

		return gridLayout;
	}
	
	private List<Item> updateTable() {
		List<Item> typeList = new ArrayList<Item>();
		List<Item> list = itemService.findByGroup(ItemConstants.GROUP_ATTACHMENT_TYPE);
		for (Item item : list) {
			if (item.getId() == ItemConstants.ITWM_Export_LOI
					|| item.getId() == ItemConstants.ITWM_Import_LOI
					|| item.getId() == ItemConstants.ITWM_Import_LOI_Draft) {
				typeList.add(item);
			}
		}
		return typeList;
	}

	private void download() {
		// 模版名称
		String templateName = "LOI_Issue_Guarantee.docx";
		String getResourceRef = loi.getResource() == null ? "" : loi.getResource().getResourceRef();
		// 模版
		WordTemplate wordTemplate = (WordTemplate) context.getBean(WordTemplate.class);
		IssueContactSheet issueContactSheet = context.getBean(IssueContactSheet.class);
		wordTemplate.initData(issueContactSheet.getConfig(loi), templateName);
		// 下载源
		StreamResource streamResource = new StreamResource(wordTemplate, getResourceRef + "签发卸货保函联系单.docx");
		FileDownloader downloader = new FileDownloader(streamResource);
		downloader.extend(downloadFile);
	}
}
