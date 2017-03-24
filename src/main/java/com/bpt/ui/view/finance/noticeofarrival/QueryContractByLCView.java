package com.bpt.ui.view.finance.noticeofarrival;

import java.io.ByteArrayInputStream;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import javax.annotation.PostConstruct;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;

import com.bpt.configure.FtpHelper;
import com.bpt.entity.Contract;
import com.bpt.entity.ContractEventFile;
import com.bpt.entity.ContractShipmentEvent;
import com.bpt.entity.Item;
import com.bpt.entity.LcResourceMapping;
import com.bpt.service.ContractShipmentEventService;
import com.bpt.service.LCResourceService;
import com.bpt.ui.view.BaseView;
import com.bpt.ui.view.finance.FinanceView;
import com.bpt.util.FileUtil;
import com.bpt.util.FtpFileReceiver;
import com.bpt.util.NotificationUtil;
import com.constant.ItemConstants;
import com.vaadin.data.util.BeanItemContainer;
import com.vaadin.navigator.ViewChangeListener.ViewChangeEvent;
import com.vaadin.server.FontAwesome;
import com.vaadin.spring.annotation.SpringView;
import com.vaadin.ui.Button;
import com.vaadin.ui.CheckBox;
import com.vaadin.ui.CustomComponent;
import com.vaadin.ui.GridLayout;
import com.vaadin.ui.HorizontalLayout;
import com.vaadin.ui.Label;
import com.vaadin.ui.Panel;
import com.vaadin.ui.Table;
import com.vaadin.ui.TextField;
import com.vaadin.ui.UI;
import com.vaadin.ui.Upload;
import com.vaadin.ui.VerticalLayout;
import com.vaadin.ui.Alignment;
import com.vaadin.ui.Table.ColumnGenerator;
import com.vaadin.ui.Upload.SucceededEvent;
import com.vaadin.ui.Upload.SucceededListener;

@SuppressWarnings("serial")
@SpringView(name = QueryContractByLCView.QUERYCONTRACTBYLC_VIEW)
public class QueryContractByLCView extends CustomComponent implements BaseView {

	public final static String QUERYCONTRACTBYLC_VIEW = "queryContractByLCView";

	private TextField searchText;
	private Button searchBtn;
	private Table table;
	private Button submitBtn;
	// 上传
	private Upload upload;
	// 接收器
	private FtpFileReceiver receiver;
	private FtpHelper ftpHelper;
	private Set<ContractEventFile> contractEventFileList = new HashSet<ContractEventFile>();
	private BeanItemContainer<Contract> contractContainer;
	private BeanItemContainer<ContractEventFile> contractEventFileContainer;
	private Set<Contract> contractList = new HashSet<Contract>();

	@Autowired
	private LCResourceService lcResourceService;
	@Autowired
	private ApplicationContext context;
	@Autowired
	private ContractShipmentEventService contractShipmentEventService;

	public QueryContractByLCView() {

	}

	@PostConstruct
	public void init() {
		initUI();
		initEvent();
		initData();
	}

	public void initUI() {
		setSizeFull();
		// 主布局
		Panel panel = new Panel();

		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.setMargin(true);
		mainLayout.setSpacing(true);
		mainLayout.setSizeFull();
		panel.setContent(mainLayout);

		// 搜索框，搜索按钮布局
		GridLayout gridBtn = buildBtn();
		mainLayout.addComponent(gridBtn);

		// 合同信息table
		Table infoTable = buildTable();
		mainLayout.addComponent(infoTable);

		// 附件信息表
		VerticalLayout loadLayout = buildLoadLayout();
		mainLayout.addComponent(loadLayout);

		// 提交按钮
		submitBtn = new Button("Submit");
		submitBtn.addStyleName("erp-btn erp-primary");
		mainLayout.addComponent(submitBtn);
		mainLayout.setComponentAlignment(submitBtn, Alignment.BOTTOM_CENTER);
		setCompositionRoot(panel);

	}

	public GridLayout buildBtn() {
		GridLayout btnGrid = new GridLayout(3, 1);
		btnGrid.setWidth("40%");
		btnGrid.addStyleName("erp-form");
		Label conditon = new Label("LC.Ref ");
		conditon.addStyleName("erp-form-label");
		btnGrid.addComponent(conditon, 0, 0);
		searchText = new TextField();
		searchText.addStyleName("erp-form-control");
		btnGrid.addComponent(searchText, 1, 0);
		searchBtn = new Button("Search");
		searchBtn.addStyleName("erp-btn erp-primary");
		btnGrid.addComponent(searchBtn, 2, 0);
		return btnGrid;
	}

	public Table buildTable() {
		table = new Table();
		table.addStyleName("erp-table erp-table-striped");
		table.setPageLength(6);

		contractContainer = new BeanItemContainer<Contract>(Contract.class);
		table.setContainerDataSource(contractContainer);

		table.setColumnHeader("action", "Action");
		table.setColumnHeader("contractId", "Contract Ref");
		table.setColumnHeader("counterpartyId", "Counter Party");
		table.setColumnHeader("roleId", "Role");
		table.setColumnHeader("statusId", "Status");
		table.setColumnHeader("contractTypeId", "Contract Type");
		table.setColumnHeader("paymentTermId", "Payment Term");
		table.setColumnHeader("operationUserId", "Operation User");

		table.addGeneratedColumn("action", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				Contract elementData = (Contract) itemId;
				CheckBox chkbox = new CheckBox();
				chkbox.addValueChangeListener(e -> {
					if (chkbox.getValue()) {
						contractList.add(elementData);
					} else {
						Iterator<Contract> stuIter = contractList.iterator();
						while (stuIter.hasNext()) {
							Contract contract = stuIter.next();
							if (contract.getId().intValue() == elementData.getId().intValue())
								stuIter.remove();
						}
					}
				});
				return chkbox;
			}
		});

		table.addGeneratedColumn("contractId", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				Contract elementData = (Contract) itemId;
				return new Label(elementData.getContractId());
			}
		});

		table.addGeneratedColumn("counterpartyId", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				Contract elementData = (Contract) itemId;
				return new Label(elementData.getCounterpartyId().getCompanyCode());
			}
		});

		table.addGeneratedColumn("roleId", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				Contract elementData = (Contract) itemId;
				return new Label(elementData.getRoleId().getName());
			}
		});

		table.addGeneratedColumn("statusId", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				Contract elementData = (Contract) itemId;
				return new Label(elementData.getStatusId().getStatusName());
			}
		});

		table.addGeneratedColumn("contractTypeId", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				Contract elementData = (Contract) itemId;
				return new Label(elementData.getContractTypeId().getName());
			}
		});

		table.addGeneratedColumn("paymentTermId", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				Contract elementData = (Contract) itemId;
				return new Label(elementData.getPaymentTermId().getName());
			}
		});

		table.addGeneratedColumn("operationUserId", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				Contract elementData = (Contract) itemId;
				return new Label(elementData.getOperationUserId().getLastname()
						+ elementData.getOperationUserId().getFirstname());
			}
		});

		table.setVisibleColumns("action", "contractId", "counterpartyId", "roleId", "statusId", "contractTypeId",
				"paymentTermId", "operationUserId");
		return table;
	}

	public VerticalLayout buildLoadLayout() {
		VerticalLayout fileLayout = new VerticalLayout();
		fileLayout.setWidth("80%");
		// 标题
		Label caption = new Label("Attachment upload");
		fileLayout.addComponent(caption);

		// 上传附件
		// 接收器
		receiver = new FtpFileReceiver();
		// 上传器
		upload = new Upload(null, receiver);
		upload.addStyleName("erp-primary");
		fileLayout.addComponent(upload);

		// 生成模版功能
		// HorizontalLayout createTemplateLayout = buildCreateTemplate();
		// fileLayout.addComponent(createTemplateLayout);

		// 附件表格功能
		Table table = buildLoadTable();
		fileLayout.addComponent(table);

		return fileLayout;
	}

	// 显示附件表格
	private Table buildLoadTable() {
		Table table = new Table();
		table.addStyleName("erp-table erp-table-striped");
		table.setPageLength(3);
		table.setWidth("100%");
		table.setColumnHeader("fileName", "File Name");
		table.setColumnHeader("fileDescription", "File Description");
		table.setColumnHeader("action", "Action");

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
				// Button downloadButton = new Button(FontAwesome.DOWNLOAD);
				//
				// // 为组件绑定下载事件
				// String oldname = contractEventFile.getFileName();
				// String newName = contractEventFile.getFileLocation();
				// FileDownloader fileDownloader = new FileDownloader(
				// new StreamResource(context.getBean(FtpSource.class, newName),
				// oldname));
				// fileDownloader.extend(downloadButton);

				// Delete Button
				Button deleteBtn = new Button(FontAwesome.TRASH_O);
				deleteBtn.addClickListener(e -> {
					// 删除
					contractEventFileList.remove(contractEventFile);
					map.remove(contractEventFile);
					contractEventFileContainer.removeAllItems();
					contractEventFileContainer.addAll(contractEventFileList);
				});
				operationLayout.addComponents(deleteBtn);
				return operationLayout;
			}
		});

		table.setVisibleColumns("fileName", "fileDescription", "action");
		return table;
	}

	private Map<ContractEventFile, byte[]> map = new HashMap<>();

	public void initEvent() {
		// 搜索按钮
		searchBtn.addClickListener(e -> {
			if (searchText.getValue().equals("")) {
				NotificationUtil.error("Please input a LC. Ref");
				return;
			}
			Set<LcResourceMapping> lcResourceMappingList = lcResourceService.findByLc(searchText.getValue());
			for (LcResourceMapping lcResourceMapping : lcResourceMappingList) {
				contractContainer.addItem(lcResourceMapping.getResource().getContract());
			}

		});

		// 上传按钮
		upload.addSucceededListener(new SucceededListener() {
			@Override
			public void uploadSucceeded(SucceededEvent event) {
				// create object
				ContractEventFile contractEventFile = new ContractEventFile();
				contractEventFile.setFileName(receiver.getOldName());
				// contractEventFile.setFileLocation(receiver.getNewName());
				if (contractEventFile.getFileName() != null && !contractEventFile.getFileName().equals("")) {
					map.put(contractEventFile, receiver.getFos().toByteArray());
					contractEventFileList.add(contractEventFile);
					contractEventFileContainer.removeAllItems();
					contractEventFileContainer.addAll(contractEventFileList);
				} else {
					NotificationUtil.error("Please select the correct file upload ");
				}
			}
		});

		/*
		 * // 创建模版按钮 createFileBtn.addClickListener(e -> { FileTemplate template
		 * = (FileTemplate) fileTemplateComboBox.getValue(); if (template ==
		 * null) { NotificationUtil.
		 * error("Plase select a file template to create a file"); return; } //
		 * 生成模版文件
		 * 
		 * // 获取模版文件名称 String filename = template.getPath();
		 * 
		 * // 合同模版 ContractTemplate contractTemplate = null; if
		 * (filename.equals("Contract.docx")) { contractTemplate =
		 * context.getBean(ContractWordTemplate.class); } else if
		 * (filename.equals("Contract.xlsx")) { contractTemplate =
		 * context.getBean(ContractExcelTemplate.class); } else {
		 * NotificationUtil.error("Template not found!"); return; }
		 * 
		 * for (Contract contract : contractList) { // 根据合同数据以及模板文件，进行初始化
		 * contractTemplate.initData(contract, filename); // 生成处理后的数据
		 * ByteArrayInputStream inputStream = (ByteArrayInputStream)
		 * contractTemplate.getStream(); // 生成新文件名，保存到FTP中的文件名 String
		 * newFilename = UUID.randomUUID().toString() + "." +
		 * FileUtil.getExtensionName(filename);
		 * 
		 * ftpHelper.storeFile(newFilename, inputStream);
		 * 
		 * ContractEventFile contractEventFile = new ContractEventFile();
		 * contractEventFile.setFileLocation(newFilename);
		 * contractEventFile.setFileDescription("模版生成文件");
		 * contractEventFile.setFileName(newFilename);
		 * contractEventFileList.add(contractEventFile);
		 * 
		 * contractEventFileContainer.removeAllItems();
		 * contractEventFileContainer.addAll(contractEventFileList); } });
		 */
		// 提交按钮
		submitBtn.addClickListener(e -> {
			if (contractList.size() < 1) {
				NotificationUtil.error("Please select a contract");
				return;
			}

			for (Contract contract : contractList) {
				ContractShipmentEvent contractShipmentEvent = new ContractShipmentEvent();

				Item eventId = new Item();
				eventId.setId(ItemConstants.ITEM_NOTICE_OF_ARRIVAL);
				contractShipmentEvent.setEventId(eventId);

				contractShipmentEvent.setContract(contract);

				contractShipmentEvent.setEventTime(new Date());

				contractShipmentEvent.setEventName("Notice of arrival");

				// 为每个合同都追加附件
				for (ContractEventFile contractEventFile : contractEventFileList) {
					// 重命名
					contractEventFile.setId(null);
					String oldName = contractEventFile.getFileName();
					String newName = UUID.randomUUID().toString() + "." + FileUtil.getExtensionName(oldName);
					contractEventFile.setFileLocation(newName);
					// 保存
					ftpHelper.storeFile(newName, new ByteArrayInputStream(map.get(contractEventFile)));
				}

				contractShipmentEventService.save(contractShipmentEvent, contractEventFileList);
			}
			submitAfter();
		});
	}

	public void initData() {
		// 初始化合同模版
		// fileTemplateContainer.addAll(fileTemplateService.findAll());
		// FTP文件处理器
		ftpHelper = context.getBean(FtpHelper.class, "/ERP/EventFile/");
	}

	public void submitAfter() {
		NotificationUtil.success("Success");
		UI.getCurrent().getNavigator().navigateTo(FinanceView.FINANCE_VIEW);
	}

	@Override
	public void enter(ViewChangeEvent event) {

	}

	@Override
	public String getPathName() {
		return "Notice of arrival";
	}

	@Override
	public FontAwesome getPathIcon() {
		return FontAwesome.FILE_WORD_O;
	}

	@Override
	public String getViewName() {
		return QUERYCONTRACTBYLC_VIEW;
	}

	@Override
	public String getParentViewName() {
		return FinanceView.FINANCE_VIEW;
	}

}
