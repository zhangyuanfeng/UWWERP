  package com.bpt.activiti.view;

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
import org.springframework.stereotype.Component;

import com.bpt.configure.FtpHelper;
import com.bpt.configure.FtpSource;
import com.bpt.entity.BLDDMapping;
import com.bpt.entity.Company;
import com.bpt.entity.Contract;
import com.bpt.entity.ContractEventFile;
import com.bpt.entity.ContractShipmentEvent;
import com.bpt.entity.Contractresource;
import com.bpt.entity.DisportDeclaration;
import com.bpt.entity.Item;
import com.bpt.entity.Ladingbill;
import com.bpt.entity.LcResourceMapping;
import com.bpt.entity.Loi;
import com.bpt.entity.LoiDetail;
import com.bpt.entity.Port;
import com.bpt.service.BLDDMappingService;
import com.bpt.service.CompanyService;
import com.bpt.service.ContractEventFileService;
import com.bpt.service.ContractShipmentEventService;
import com.bpt.service.ContractresourceService;
import com.bpt.service.DisportDeclarationService;
import com.bpt.service.ItemService;
import com.bpt.service.LCResourceService;
import com.bpt.service.LoiDetailService;
import com.bpt.service.LoiService;
import com.bpt.ui.component.ERPPanel;
import com.bpt.ui.view.physical.Contract.ContractDetail;
import com.bpt.ui.view.physical.Contract.LC.template.WordTemplate;
import com.bpt.ui.view.physical.Contract.loi.LoiDetailCard;
import com.bpt.ui.view.physical.Contract.loi.template.ExcelTemplate;
import com.bpt.ui.view.physical.Contract.loi.template.IssueContactExcelSheet;
import com.bpt.ui.view.physical.Contract.loi.template.IssueContactSheet;
import com.bpt.ui.view.physical.Contract.LC.template.WordTemplate;
import com.bpt.ui.view.physical.Contract.loi.template.IssueContactSheet;
import com.bpt.util.FtpFileReceiver;
import com.bpt.util.StringUtils;
import com.constant.ItemConstants;
import com.constant.ItemEnum;
import com.constant.StringConstants;
import com.vaadin.data.util.BeanItemContainer;
import com.vaadin.server.FileDownloader;
import com.vaadin.server.FontAwesome;
import com.vaadin.server.StreamResource;
import com.vaadin.spring.annotation.UIScope;
import com.vaadin.ui.AbstractSelect.ItemCaptionMode;
import com.vaadin.ui.Alignment;
import com.vaadin.ui.Button;
import com.vaadin.ui.ComboBox;
import com.vaadin.ui.CustomComponent;
import com.vaadin.ui.GridLayout;
import com.vaadin.ui.HorizontalLayout;
import com.vaadin.ui.Label;
import com.vaadin.ui.Panel;
import com.vaadin.ui.Table;
import com.vaadin.ui.Table.ColumnGenerator;
import com.vaadin.ui.TextField;
import com.vaadin.ui.Upload;
import com.vaadin.ui.VerticalLayout;

@SuppressWarnings("serial")
@Component
@UIScope
public class ConfirmLoiView extends CustomComponent {

	@Autowired
	private ItemService itemService;
	@Autowired
	private CompanyService companyService;
	@Autowired
	private LoiService loiService;
	@Autowired
	private LoiDetailService loiDetailService;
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
	
	private VerticalLayout cardsLayout;

	private ComboBox importDeliverValue;
	private ComboBox importIssuerValue;
	private TextField remarkValue;
	
	private BeanItemContainer<Company> advisingTradeContainer;
	
	private Loi loi;
	private Contract contract;
	
	private Table attachmentTable;
	private Upload upload;
	private BeanItemContainer<ContractEventFile> loiEventFileContainer;
	private Set<ContractEventFile> contractEventFileList = new HashSet<ContractEventFile>();
	private Map<ContractEventFile, byte[]> contractEventFileMap = new HashMap<>();
	
	private Button downloadFile;
	private Button downloadExcelFile;
	
	private FtpHelper ftpSource;
	@Autowired
	private ContractEventFileService contractEventFileService;
	
	@Autowired
	private ApplicationContext context;

	@PostConstruct
	private void init() {
		initUI();
	}

	public void initData(Loi loi) {
		this.loi = loi;
		if (loi.getContract() != null)
			this.contract = loi.getContract();
		
		List<LoiDetail> loiDetailList = loiDetailService.findByLoi(loi);
		
		for (LoiDetail loiDetail : loiDetailList ) {
			LoiDetailCard card = context.getBean(LoiDetailCard.class);
			card.initData(loiDetail, null);
			card.getSelect().setVisible(false);
			card.setEnabled(false);
			
			cardsLayout.addComponent(card);
		}
		
		if (loiDetailList.size() > 1) {
			cardsLayout.setHeight("500px");
		}
		
		if(loi.getRemark()!=null){
			remarkValue.setValue(loi.getRemark());
		}else{
			remarkValue.setValue("");
		}
		
		if(loi.getImportIssuer()!=null){
			importIssuerValue.setValue(loi.getImportIssuer());
		}else{
			Company PSU = companyService.findByCode("PSU");
			
			importIssuerValue.setValue(PSU);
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
		contractEventFileList.clear();
		contractEventFileList.addAll(list);
		loiEventFileContainer.addAll(contractEventFileList);
		
		download();

//		if (!StringUtils.isTrimEmpty(counterPartyValue.getValue())) {
//			if (counterPartyValue.getValue().indexOf("力拓") != -1
//					|| counterPartyValue.getValue().indexOf("RIO TINTO IRON ORE ASIA PTE LTD") != -1) {
//				downloadExcelFile.setVisible(true);
//			}
//		}
	}
	
	private void initUI() {
		Panel panel = new Panel();
		setCompositionRoot(panel);
		panel.addStyleName("erp-p-0 erp-nobackground erp-noshadow erp-noborder");
		
		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.setSpacing(true);
		mainLayout.setMargin(true);
		panel.setContent(mainLayout);
		
		ERPPanel basicInfoPanel = new ERPPanel();
		mainLayout.addComponent(basicInfoPanel);
		mainLayout.setExpandRatio(basicInfoPanel, 1.0f);
		
		// 输入组件
		VerticalLayout bodyLayout = new VerticalLayout();
		basicInfoPanel.addBodyContent(bodyLayout);
		
		cardsLayout = new VerticalLayout();
		cardsLayout.addStyleName("erp-componentAutoHeight erp-scrollable-y");
		cardsLayout.setWidth("100%");
		cardsLayout.setHeight("245px");
		cardsLayout.setSpacing(true);
		
		GridLayout gridLayout = buildGridLayout();
		
		bodyLayout.addComponents(cardsLayout, gridLayout);
		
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

		
		downloadExcelFile = new Button(StringConstants.DOWNLOAD + " Excel File");
		actionLayout.addComponents(downloadExcelFile);
		
		downloadExcelFile.addStyleName("erp-btn erp-primary");
		
		downloadExcelFile.setVisible(false);
	}

	private GridLayout buildGridLayout() {
		// 表单布局
		GridLayout gridLayout = new GridLayout(6, 7);
		gridLayout.addStyleName("erp-form-view");
		gridLayout.setWidth("100%");
		
		BeanItemContainer<Company> advisingTradeContainer = new BeanItemContainer<Company>(Company.class);
		advisingTradeContainer.removeAllItems();
		
		List<Company> advisingTradeList = companyService.findByCompanyTypeId(ItemEnum.getInstance().COMMERCIAL_TRADER.getId());
		advisingTradeContainer.addAll(advisingTradeList);
		
		// 下家签发
		Label importDeliverLabel = new Label(StringConstants.Import_Deliver);
		importDeliverLabel.addStyleName("erp-form-label");
		gridLayout.addComponent(importDeliverLabel, 0, 5);

		importDeliverValue = new ComboBox();
		importDeliverValue.setEnabled(false);
		importDeliverValue.setContainerDataSource(advisingTradeContainer);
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
		importIssuerValue.setContainerDataSource(advisingTradeContainer);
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

		
		// 力拓LOI
		IssueContactExcelSheet issueContactExcelSheet = context.getBean(IssueContactExcelSheet.class);
		ExcelTemplate excelTemplate = context.getBean(ExcelTemplate.class);
		excelTemplate.initData(issueContactExcelSheet.getConfig(loi), "LOI_Issue_Guarantee.xlsx");
		StreamResource excelStreamResource = new StreamResource(excelTemplate, getResourceRef + "签发卸货保函联系单.xlsx");
		FileDownloader excelDownloader = new FileDownloader(excelStreamResource);
		excelDownloader.extend(downloadExcelFile);
	}
}