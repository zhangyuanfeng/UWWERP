package com.bpt.ui.view.finance.noticeofarrival;

import java.io.ByteArrayInputStream;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.Vector;
import javax.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import com.bpt.entity.ArrivalNotice;
import com.bpt.entity.ContractEventFile;
import com.bpt.entity.ContractShipmentEvent;
import com.bpt.entity.Item;
import com.bpt.entity.LcResourceMapping;
import com.bpt.entity.Letterofcredit;
import com.bpt.entity.User;
import com.bpt.service.ArrivalNoticeService;
import com.bpt.service.ContractShipmentEventService;
import com.bpt.service.FtpService;
import com.bpt.service.LCResourceService;
import com.bpt.service.LCService;
import com.bpt.ui.component.ConfirmButton;
import com.bpt.ui.component.FilePreviewWindow;
import com.bpt.ui.view.BaseView;
import com.bpt.ui.view.finance.FinanceView;
import com.bpt.util.FileUtil;
import com.bpt.util.FtpFileReceiver;
import com.bpt.util.NotificationUtil;
import com.constant.ItemConstants;
import com.constant.ItemEnum;
import com.constant.StringConstants;
import com.vaadin.v7.data.util.BeanItemContainer;
import com.vaadin.navigator.ViewChangeListener.ViewChangeEvent;
import com.vaadin.server.FontAwesome;
import com.vaadin.server.VaadinSession;
import com.vaadin.spring.annotation.SpringView;
import com.vaadin.ui.Button;
import com.vaadin.v7.ui.CheckBox;
import com.vaadin.ui.CustomComponent;
import com.vaadin.v7.ui.DateField;
import com.vaadin.ui.GridLayout;
import com.vaadin.v7.ui.HorizontalLayout;
import com.vaadin.v7.ui.Label;
import com.vaadin.ui.Panel;
import com.vaadin.v7.ui.Table;
import com.vaadin.v7.ui.TextField;
import com.vaadin.ui.UI;
import com.vaadin.v7.ui.Upload;
import com.vaadin.v7.ui.VerticalLayout;
import com.vaadin.ui.Alignment;
import com.vaadin.v7.ui.Table.ColumnGenerator;
import com.vaadin.v7.ui.Upload.SucceededEvent;
import com.vaadin.v7.ui.Upload.SucceededListener;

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
	private Set<ContractEventFile> contractEventFileList = new HashSet<ContractEventFile>();
	private BeanItemContainer<LcResourceMapping> contractContainer;
	private BeanItemContainer<ContractEventFile> contractEventFileContainer;
	private Set<LcResourceMapping> contractList = new HashSet<LcResourceMapping>();
	private DateField lastPaymentDate;

	@Autowired
	private LCResourceService lcResourceService;
	@Autowired
	private ApplicationContext context;
	@Autowired
	private ContractShipmentEventService contractShipmentEventService;
	@Autowired
	private LCService lcService;
	@Autowired
	private ArrivalNoticeService arrivalNoticeService;
	@Autowired
	private FtpService ftpService;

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
		setCompositionRoot(panel);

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
		submitBtn = new Button(StringConstants.SUBMIT);
		submitBtn.addStyleName("erp-btn erp-primary");
		mainLayout.addComponent(submitBtn);
		mainLayout.setComponentAlignment(submitBtn, Alignment.BOTTOM_CENTER);

	}

	public GridLayout buildBtn() {
		GridLayout btnGrid = new GridLayout(3, 1);
		btnGrid.setWidth("40%");
		btnGrid.addStyleName("erp-form");
		Label conditon = new Label(StringConstants.LC_Reference);
		conditon.addStyleName("erp-form-label");
		btnGrid.addComponent(conditon, 0, 0);
		searchText = new TextField();
		searchText.addStyleName("erp-form-control");
		btnGrid.addComponent(searchText, 1, 0);
		searchBtn = new Button(StringConstants.Search);
		searchBtn.addStyleName("erp-btn erp-primary");
		btnGrid.addComponent(searchBtn, 2, 0);
		return btnGrid;
	}

	public Table buildTable() {
		table = new Table();
		table.addStyleName("erp-table erp-table-striped");
		table.setPageLength(6);

		contractContainer = new BeanItemContainer<LcResourceMapping>(LcResourceMapping.class);
		table.setContainerDataSource(contractContainer);

		table.setColumnHeader("select", StringConstants.Select);
		table.setColumnHeader("LCRef", StringConstants.LC_Reference);
		table.setColumnHeader("resourceId", StringConstants.RESOURCE_REF);
		table.setColumnHeader("counterpartyId", StringConstants.COUNTER_PARTY);
		table.setColumnHeader("roleId", StringConstants.USER_ROLE);
		table.setColumnHeader("paymentTermId", StringConstants.Payment_Terms);
		table.setColumnHeader("operationUserId", StringConstants.OPERATION_USER);

		table.addGeneratedColumn("select", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				LcResourceMapping elementData = (LcResourceMapping) itemId;
				CheckBox chkbox = new CheckBox();
				chkbox.addValueChangeListener(e -> {
					if (chkbox.getValue()) {
						Iterator<LcResourceMapping> stuIter = contractList.iterator();
						if (stuIter.hasNext()) {
							LcResourceMapping contract = stuIter.next();
							if (!contract.getResource().getContract().getId()
									.equals(elementData.getResource().getContract().getId())) {

								NotificationUtil.error("Please select the same contract.");
								chkbox.setValue(false);
								return;
							}
						}
						contractList.add(elementData);

					} else {
						Iterator<LcResourceMapping> stuIter = contractList.iterator();
						while (stuIter.hasNext()) {
							LcResourceMapping contract = stuIter.next();
							if (contract.getId().intValue() == elementData.getId().intValue())
								stuIter.remove();
						}
					}
				});
				return chkbox;
			}
		});

		table.addGeneratedColumn("LCRef", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				LcResourceMapping elementData = (LcResourceMapping) itemId;
				return new Label(elementData.getLetterofcredit().getLcReference());
			}
		});

		table.addGeneratedColumn("resourceId", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				LcResourceMapping elementData = (LcResourceMapping) itemId;
				return new Label(elementData.getResource().getResourceRef());
			}
		});

		table.addGeneratedColumn("counterpartyId", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				LcResourceMapping elementData = (LcResourceMapping) itemId;
				return new Label(elementData.getResource().getContract().getCounterpartyId().getCompanyName());
			}
		});

		table.addGeneratedColumn("roleId", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				LcResourceMapping elementData = (LcResourceMapping) itemId;
				return new Label(elementData.getResource().getContract().getRoleId().getName());
			}
		});

		table.addGeneratedColumn("paymentTermId", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				LcResourceMapping elementData = (LcResourceMapping) itemId;
				if(elementData.getResource()!=null&&elementData.getResource().getContract()!=null&&elementData.getResource().getContract().getPaymentTermId()!=null)
					return new Label(elementData.getResource().getContract().getPaymentTermId().getName());
				else
					return new Label("");
			}
		});

		table.addGeneratedColumn("operationUserId", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				LcResourceMapping elementData = (LcResourceMapping) itemId;
				return new Label(elementData.getResource().getContract().getOperationUserId().getLastname()
						+ elementData.getResource().getContract().getOperationUserId().getFirstname());
			}
		});

		table.setVisibleColumns("select", "LCRef", "resourceId", "counterpartyId", "roleId", "paymentTermId",
				"operationUserId");
		return table;
	}

	public VerticalLayout buildLoadLayout() {
		VerticalLayout fileLayout = new VerticalLayout();
		fileLayout.setSpacing(true);
		fileLayout.setWidth("80%");
		// 标题
		Label caption = new Label(StringConstants.Attachment_upload);
		fileLayout.addComponent(caption);

		// 上传附件
		// 接收器
		receiver = new FtpFileReceiver();
		// 上传器
		upload = new Upload(null, receiver);
		upload.addStyleName("erp-primary");

		HorizontalLayout horLayout = new HorizontalLayout();
		horLayout.setSpacing(true);
		GridLayout grid = new GridLayout(2, 1);
		grid.addStyleName("erp-form");
		Label dateLabel = new Label(StringConstants.LAST_PAYMENT_DATE);
		dateLabel.addStyleName("erp-form-label");
		grid.addComponent(dateLabel, 0, 0);
		lastPaymentDate = new DateField();
		lastPaymentDate.setRequired(true);
		lastPaymentDate.addStyleName("erp-form-control");
		grid.addComponent(lastPaymentDate, 1, 0);
		horLayout.addComponents(upload, grid);

		fileLayout.addComponent(horLayout);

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
				if (contractEventFile.getFileDescription() != null)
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

				// Delete Button
				ConfirmButton deleteBtn = new ConfirmButton(FontAwesome.TRASH_O, StringConstants.CONFIRM_DELETE);
				deleteBtn.addClickListener(e -> {
					// 删除
					contractEventFileList.remove(contractEventFile);
					map.remove(contractEventFile);
					contractEventFileContainer.removeAllItems();
					contractEventFileContainer.addAll(contractEventFileList);
				});
				operationLayout.addComponents(deleteBtn);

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

	private Map<ContractEventFile, byte[]> map = new HashMap<>();

	public void initEvent() {
		// 搜索按钮
		searchBtn.addClickListener(e -> {
			if (searchText.getValue().equals("")) {
				NotificationUtil.error("Please input a LC. Ref");
				return;
			}
			contractContainer.removeAllItems();
			List<LcResourceMapping> LcResourceMappingList = lcResourceService.findByImportLc(searchText.getValue());
			List<LcResourceMapping> AddLcResourceMappingList = new Vector();
			contractList.clear();
			for (LcResourceMapping lcResourceMapping : LcResourceMappingList) {
				Boolean addFlag = false;
				for (LcResourceMapping lcResource : AddLcResourceMappingList) {
					if (lcResource.getResource().getContract().getId() == lcResourceMapping.getResource().getContract()
							.getId()) {
						addFlag = true;
						break;
					}
				}
				if (!addFlag) {
					AddLcResourceMappingList.add(lcResourceMapping);
					contractContainer.addBean(lcResourceMapping);
				}
			}
		});

		upload.addFailedListener((e) -> {
			NotificationUtil.error("Upload failed, Try again!");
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
		 * ftpService.storeFile("EventFile",newFilename, inputStream);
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
			if (contractList.size() == 0) {
				NotificationUtil.error(StringConstants.PLEASE_SELECT_A_CONTRACT);
				return;
			}

			if (lastPaymentDate.getValue() == null) {
				NotificationUtil.error(StringConstants.LAST_PAYMENT_DATE_CAN_NOT_BE_NULL);
				return;
			}

			if (contractEventFileList.size() == 0) {
				NotificationUtil.error(StringConstants.PLEASE_UPLOAD_A_FILE);
				return;
			}

			for (LcResourceMapping lcResourceMapping : contractList) {
				ContractShipmentEvent contractShipmentEvent = new ContractShipmentEvent();

				Item eventId = new Item();
				eventId.setId(ItemConstants.ITEM_NOTICE_OF_ARRIVAL);
				contractShipmentEvent.setEventId(eventId);

				contractShipmentEvent.setContract(lcResourceMapping.getResource().getContract());
				// 加入资源
				contractShipmentEvent.setContractresource(lcResourceMapping.getResource());

				contractShipmentEvent.setEventTime(new Date());

				Letterofcredit lc = lcResourceMapping.getLetterofcredit();

				contractShipmentEvent.setEventName("Notice of Arrival L/C:" + lc.getLcReference());

				lc.setDocReciveDate(new Date());

				lcService.save(lc);

				Set<ContractEventFile> contractEventFileLis = new HashSet<>();
				// 为每个合同都追加附件
				for (ContractEventFile contractEventFile : contractEventFileList) {
					// 重命名
					contractEventFile.setId(null);
					String oldName = contractEventFile.getFileName();
					String newName = UUID.randomUUID().toString() + "." + FileUtil.getExtensionName(oldName);
					contractEventFile.setFileLocation(newName);
					contractEventFile.setEventLinkId(ItemConstants.ITEM_NOTICE_OF_ARRIVAL);
					contractEventFile.setUploadTime(new Date());
					contractEventFile.setAttachmentType(ItemEnum.getInstance().ATTACHMENT_TYPE_ARRIVAL_NOTICE.getItem());
					contractEventFile.setUpLoadUser(getCurrentUser());
					contractEventFile.setEventLinkType("Notice of Arrival");
					// 保存
					try {
						ftpService.storeFile("EventFile", newName,
								new ByteArrayInputStream(map.get(contractEventFile)));
						contractEventFileLis.add(contractEventFile);
					} catch (Exception e1) {
						NotificationUtil.error(StringConstants.PLEASE_UPLOAD_FAIL);
						return;
					}

				}

				contractShipmentEvent = contractShipmentEventService.save(contractShipmentEvent, contractEventFileLis);

				// 添加一个最晚付款日期,保存到notice arrival 表 BE-734
				ArrivalNotice arrivalNotice = new ArrivalNotice();
				arrivalNotice.setContractId(lcResourceMapping.getResource().getContract());
				arrivalNotice.setLcid(lc.getId());
				arrivalNotice.setPaymentDueDate(lastPaymentDate.getValue());
				arrivalNotice.setCreateDate(new Date());
				arrivalNotice.setOperatorId(getCurrentUser());
				arrivalNotice.setEventId(contractShipmentEvent.getId());

				arrivalNoticeService.save(arrivalNotice);

			}
			submitAfter();
		});
	}

	public void initData() {
		// 初始化合同模版
		// fileTemplateContainer.addAll(fileTemplateService.findAll());
		// FTP文件处理器

	}

	public void submitAfter() {
		NotificationUtil.success("Success");
		UI.getCurrent().getNavigator().navigateTo(NoticeLCArrivalView.NOTICEARRIVAL_VIEW);
	}

	@Override
	public void enter(ViewChangeEvent event) {

	}

	@Override
	public String getPathName() {
		return StringConstants.Notice_of_arrival;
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

	private User getCurrentUser() {
		return (User) VaadinSession.getCurrent().getAttribute(User.class.getName());
	}
}
