package com.bpt.ui.view.physical.Contract.blpool;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.annotation.PostConstruct;

import org.activiti.engine.FormService;
import org.activiti.engine.RepositoryService;
import org.activiti.engine.repository.ProcessDefinition;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import com.bpt.entity.BLPool;
import com.bpt.entity.BLResourceMapping;
import com.bpt.entity.BLTransfer;
import com.bpt.entity.BLTransferDetail;
import com.bpt.entity.BLTransferMapping;
import com.bpt.entity.Company;
import com.bpt.entity.CompanyTeam;
import com.bpt.entity.ContractEventFile;
import com.bpt.entity.Item;
import com.bpt.entity.Ladingbill;
import com.bpt.entity.User;
import com.bpt.service.ActivityControlService;
import com.bpt.service.BLMappingService;
import com.bpt.service.BLPoolService;
import com.bpt.service.BLResourceMappingService;
import com.bpt.service.BLTransferDetailService;
import com.bpt.service.BLTransferMappingService;
import com.bpt.service.BLTransferService;
import com.bpt.service.CommodityService;
import com.bpt.service.FtpService;
import com.bpt.service.ItemService;
import com.bpt.service.UserMemeberService;
import com.bpt.service.UserService;
import com.bpt.ui.component.ConfirmButton;
import com.bpt.util.NotificationUtil;
import com.bpt.util.NumberUtils;
import com.bpt.util.ObjectUtils;
import com.bpt.util.StringUtils;
import com.constant.ItemConstants;
import com.constant.ItemEnum;
import com.constant.StringConstants;
import com.vaadin.server.FileDownloader;
import com.vaadin.server.StreamResource;
import com.vaadin.server.StreamResource.StreamSource;
import com.vaadin.server.VaadinSession;
import com.vaadin.ui.Alignment;
import com.vaadin.ui.Button;
import com.vaadin.ui.GridLayout;
import com.vaadin.ui.Panel;
import com.vaadin.ui.UI;
import com.vaadin.ui.Window;
import com.vaadin.v7.data.util.BeanItemContainer;
import com.vaadin.v7.ui.AbstractSelect.ItemCaptionMode;
import com.vaadin.v7.ui.ComboBox;
import com.vaadin.v7.ui.DateField;
import com.vaadin.v7.ui.HorizontalLayout;
import com.vaadin.v7.ui.Label;
import com.vaadin.v7.ui.Table;
import com.vaadin.v7.ui.Table.ColumnGenerator;
import com.vaadin.v7.ui.TextArea;
import com.vaadin.v7.ui.TextField;
import com.vaadin.v7.ui.VerticalLayout;

@SuppressWarnings("serial")
@Component
@Scope("prototype")
public class ApplyBLTransferWindow extends Window {

	@Autowired
	private ItemService itemService;
	@Autowired
	private BLTransferService bLTransferService;
	@Autowired
	private BLTransferDetailService bLTransferDetailService;
	@Autowired
	private UserService userService;
	@Autowired
	private BLResourceMappingService bLResourceMappingService;
	@Autowired
	private BLTransferMappingService blTransferMappingService;
	@Autowired
	private BLPoolService bLPoolService;
	@Autowired
    private UserMemeberService userMemeberService;
	@Autowired
	private RepositoryService repositoryService;
	@Autowired
	private FormService formService;
	@Autowired
	private FtpService ftpService;
	@Autowired
	private ActivityControlService acService;
	@Autowired
	private CommodityService commodityService;
	@Autowired
	private ApplicationContext context;
	
	@Autowired
	private BLMappingService blMappingService;

	private TextField transferRefValue;
	private Label counterpartyValue;
	private ComboBox operationUserValue;
	private ComboBox transferTypeValue;
	private DateField sendDateValue;
	private TextField dhlNoValue;
	private TextArea notesValue;

	private Table lbTable;
	private Table table;

	private BeanItemContainer<User> operationUserContainer;
	private BeanItemContainer<Item> transferTypeContainer;
	private BeanItemContainer<BLTransferDetail> container;
	private BeanItemContainer<BLTransferMapping> blTransferMappingContainer;
	private Button submit;
	private Button selectFile;
	private Button selectLBBtn;

	private SimpleDateFormat formater = new SimpleDateFormat("yyyy-MM-dd");

	private Company counterparty;
	private BLTransfer bLTransfer;
	private List<BLTransferDetail> bLTransferDetails = new ArrayList<>();
	private List<BLTransferDetail> deletedBLTransferDetails = new ArrayList<>();
	private List<BLTransferMapping> blTransferMappingList = new ArrayList<>();
	private List<BLTransferMapping> deleteBLTransferMappingList = new ArrayList<>();

	@PostConstruct
	private void init() {
		initUI();
		initEvent();
		initData();
	}

	// 提交后关闭
	private void commitAfter() {
		close();
		ContractBLPoolView view = (ContractBLPoolView) UI.getCurrent().getNavigator().getCurrentView();
		view.refresh();
	}

	private void initEvent() {
		// 选择提单按钮
		selectLBBtn.addClickListener(e -> {
			Window SelectBLByCounterpartyWindow = context.getBean(SelectBLByCounterpartyWindow.class, this);
			UI.getCurrent().addWindow(SelectBLByCounterpartyWindow);
		});

		// 选择附件按钮
		selectFile.addClickListener(e -> {
			Window window = context.getBean(SelectFileByCounterpartyWindow.class, this);
			UI.getCurrent().addWindow(window);
		});

		// 保存按钮
		submit.addClickListener(e -> {

			if (transferRefValue.getValue().trim().equals("")) {
				NotificationUtil.error(StringConstants.BLTRANSFER_REF + "can not be null.");
				return;
			}
			
			if (dhlNoValue.getValue().trim().equals("")) {
				NotificationUtil.error(StringConstants.DHL_NO + "can not be null.");
				return;
			}
			
			if (ObjectUtils.isEmpty(blTransferMappingList)) {
				NotificationUtil.error("Please select LadingBill.");

				return;
			}
			
			if (StringUtils.isTrimEmpty(counterpartyValue.getValue())) {
				NotificationUtil.error("Please select Counterparty.");

				return;
			}
			
			// 保存提单与转单匹配信息
			for (BLTransferMapping blTransferMapping : blTransferMappingList) {
				if(blTransferMappingService.findActiveBLTransferByBL(blTransferMapping.getLadingBillId())!=null) {				
					NotificationUtil.error("BL has been selected other Transfer request");

					return;
				}
			}
			
			User user = getCurrentUser();

			if (operationUserValue.getValue() != null)
				bLTransfer.setOperationUser((User) operationUserValue.getValue());

			// 状态为pending approve
			bLTransfer.setStatus(ItemEnum.getInstance().BL_TRANSFER_STATUS_PENDING_APPROVE.getItem());

			if (transferTypeValue.getValue() != null)
				bLTransfer.setTransferType((Item) transferTypeValue.getValue());

			bLTransfer.setDhlNo(dhlNoValue.getValue());
			bLTransfer.setTransferRef(transferRefValue.getValue());
			bLTransfer.setSendDate(sendDateValue.getValue());

			bLTransfer.setNotes(notesValue.getValue());

			if (bLTransfer.getId() == null) {
				bLTransfer.setCreateUser(user);
				bLTransfer.setCreateDate(new Date());
			}

			bLTransferService.save(bLTransfer);

			for (BLTransferMapping blTransferMapping : deleteBLTransferMappingList) {
				if (blTransferMapping.getId() != null) {
					blTransferMappingService.delete(blTransferMapping);
				}
			}
			
			// 保存提单与转单匹配信息
			for (BLTransferMapping blTransferMapping : blTransferMappingList) {
				if(blTransferMappingService.findActiveBLTransferByBL(blTransferMapping.getLadingBillId())==null) {		
					
					blTransferMappingService.save(blTransferMapping);
		
					BLPool bLPool = bLPoolService.findByLadingbill(blTransferMapping.getLadingBillId());
					bLPool.setStatus(ItemEnum.getInstance().BL_PENDING_APPROVAL.getItem());
					
					bLPoolService.save(bLPool);
				}
			}

			for (BLTransferDetail bLTransferDetail : deletedBLTransferDetails) {
				if (bLTransferDetail.getId() != null)
					bLTransferDetailService.delete(bLTransferDetail);
			}

			for (BLTransferDetail bLTransferDetail : bLTransferDetails) {
				bLTransferDetailService.save(bLTransferDetail);
			}

			// 这里需要再保存一次，以便触发状态更新事件
			bLTransferService.save(bLTransfer);
			
			CompanyTeam costCenter = null;
			List<CompanyTeam> teamList = 
					userMemeberService.findTeamByUserAndDepartmentName(user, "Business Department");
			if (!ObjectUtils.isEmpty(teamList)) {
				costCenter = teamList.get(0);
			}
			
			if (costCenter == null) {
				teamList = userMemeberService.findTeamByDepartmentName("Business Department");
				if (!ObjectUtils.isEmpty(teamList)) {
					costCenter = teamList.get(0);
				}
			}

			String proceeName = acService.findByTeamIdAndProcessName(costCenter, "BLTransfer");
			
			ProcessDefinition processDefintition = repositoryService.createProcessDefinitionQuery()
					.processDefinitionKey(proceeName).latestVersion().singleResult();
			if(processDefintition!=null){
				Map<String, String> variables = new HashMap<String, String>();
				variables.put("costCenter", costCenter.getCostCenterCode());
				variables.put("eventType", "BLTransfer");
				variables.put("eventAction", "Submit");
				variables.put("eventUser", getCurrentUser().getUserid());
				variables.put("eventId", bLTransfer.getId().toString());
	
				formService.submitStartFormData(processDefintition.getId(), variables);
			}else{
				NotificationUtil.error("Cannot found approve loop!");
				return;
			}	

			commitAfter();
		});
	}

	private GridLayout buildGridLayout() {
		// 表单布局
		GridLayout gridLayout = new GridLayout(4, 4);
		gridLayout.setWidth("100%");
		gridLayout.setSpacing(true);
		gridLayout.addStyleName("erp-form");

		// 编号
		Label transferRefLabel = new Label(StringConstants.BLTRANSFER_REF);
		gridLayout.addComponent(transferRefLabel, 0, 0);
		transferRefValue = new TextField();
		transferRefValue.setRequired(true);
		transferRefValue.setRequiredError(StringConstants.BLTRANSFER_REF + "can not be null.");
		gridLayout.addComponent(transferRefValue, 1, 0);

		// 合同号
		Label contractRefLabel = new Label(StringConstants.COUNTERPARTY);
		gridLayout.addComponent(contractRefLabel, 2, 0);
		counterpartyValue = new Label();
		gridLayout.addComponent(counterpartyValue, 3, 0);

		// 操作人员
		Label operationUserLabel = new Label(StringConstants.OPERATION_USER);
		gridLayout.addComponent(operationUserLabel, 0, 1);
		operationUserContainer = new BeanItemContainer<User>(User.class);
		operationUserValue = new ComboBox();
		operationUserValue.setContainerDataSource(operationUserContainer);
		operationUserValue.setItemCaptionMode(ItemCaptionMode.EXPLICIT);
		gridLayout.addComponent(operationUserValue, 1, 1);

		// 发送日期
		Label sendDateLabel = new Label(StringConstants.SEND_DATE);
		gridLayout.addComponent(sendDateLabel, 2, 1);
		sendDateValue = new DateField();
		gridLayout.addComponent(sendDateValue, 3, 1);

		// 类型
		Label transferTypeLabel = new Label(StringConstants.TRANSFER_TYPE);
		gridLayout.addComponent(transferTypeLabel, 0, 2);
		transferTypeContainer = new BeanItemContainer<Item>(Item.class);
		transferTypeValue = new ComboBox();
		transferTypeValue.setContainerDataSource(transferTypeContainer);
		transferTypeValue.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		transferTypeValue.setItemCaptionPropertyId("name");
		gridLayout.addComponent(transferTypeValue, 1, 2);

		// dhl_no
		Label dhlNoLabel = new Label(StringConstants.DHL_NO);
		gridLayout.addComponent(dhlNoLabel, 2, 2);
		dhlNoValue = new TextField();
		dhlNoValue.setRequired(true);
		dhlNoValue.setRequiredError(StringConstants.DHL_NO + "can not be null.");
		gridLayout.addComponent(dhlNoValue, 3, 2);

		// notes
		Label notesLabel = new Label(StringConstants.Notes);
		gridLayout.addComponent(notesLabel, 0, 3);
		notesValue = new TextArea();
		notesValue.setHeight("60px");
		notesValue.setWidth("90%");
		gridLayout.addComponent(notesValue, 1, 3, 3, 3);

		return gridLayout;
	}

	private void initUI() {
		setModal(true);
		center();
		setWidth("800px");
		setCaption(StringConstants.BLTransfer);

		Panel panel = new Panel();
		setContent(panel);

		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.setSpacing(true);
		mainLayout.setMargin(true);
		panel.setContent(mainLayout);

		// 输入组件
		GridLayout gridLayout = buildGridLayout();
		mainLayout.addComponent(gridLayout);
		// 选择提单按钮
		selectLBBtn = new Button(StringConstants.Select_LadingBill + " By Counterparty");
		selectLBBtn.addStyleName("erp-btn erp-primary");
		mainLayout.addComponents(selectLBBtn);

		// 提单信息table
		lbTable = buildLBTable();
		mainLayout.addComponents(lbTable);
		// 选择附件按钮
		selectFile = new Button(StringConstants.CHOOSE_FILE + " By Counterparty");
		selectFile.addStyleName("erp-btn erp-primary");
		mainLayout.addComponents(selectFile);
		// 附件信息显示table
		table = buildTable();
		mainLayout.addComponent(table);

		// 提交
		submit = new Button(StringConstants.SUBMIT);
		submit.addStyleName("erp-btn erp-primary");
		mainLayout.addComponents(submit);
		mainLayout.setComponentAlignment(submit, Alignment.MIDDLE_CENTER);
	}

	private Table buildTable() {
		Table table = new Table();
		table.setWidth("100%");
		table.setPageLength(3);
		table.addStyleName("erp-table erp-table-striped");

		container = new BeanItemContainer<>(BLTransferDetail.class);
		table.setContainerDataSource(container);
		table.addGeneratedColumn("action", new ColumnGenerator() {

			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				BLTransferDetail bLTransferDetail = (BLTransferDetail) itemId;

				HorizontalLayout btnLayout = new HorizontalLayout();
				ConfirmButton delete = new ConfirmButton(StringConstants.DELETE, StringConstants.CONFIRM_DELETE);
				delete.addStyleName("link erp-txt-blue");
				btnLayout.addComponent(delete);
				delete.addClickListener(e -> {

					bLTransferDetails.remove(bLTransferDetail);
					deletedBLTransferDetails.add(bLTransferDetail);
					container.removeItem(bLTransferDetail);
				});

				Button download = new Button(StringConstants.DOWNLOAD);
				download.addStyleName("link");
				ContractEventFile contractEventFile = bLTransferDetail.getContractEventFile();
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
				fileDownloader.extend(download);
				btnLayout.addComponent(download);

				return btnLayout;
			}
		});
		table.addGeneratedColumn("fileName", new ColumnGenerator() {

			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				BLTransferDetail bLTransferDetail = (BLTransferDetail) itemId;
				if (bLTransferDetail.getContractEventFile().getFileName() == null)
					return null;
				return new Label(bLTransferDetail.getContractEventFile().getFileName());
			}
		});
		table.addGeneratedColumn("fileDescription", new ColumnGenerator() {

			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				BLTransferDetail bLTransferDetail = (BLTransferDetail) itemId;
				if (bLTransferDetail.getContractEventFile().getFileDescription() == null)
					return null;
				return new Label(bLTransferDetail.getContractEventFile().getFileDescription());
			}
		});
		table.addGeneratedColumn("uploadTime", new ColumnGenerator() {

			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				BLTransferDetail bLTransferDetail = (BLTransferDetail) itemId;
				if (bLTransferDetail.getContractEventFile().getUploadTime() == null)
					return null;
				return new Label(formater.format(bLTransferDetail.getContractEventFile().getUploadTime()));
			}
		});

		table.setColumnHeader("fileName", StringConstants.FILE_NAME);
		table.setColumnHeader("fileDescription", StringConstants.DESCRIPTION);
		table.setColumnHeader("uploadTime", StringConstants.DATE);
		table.setColumnHeader("action", StringConstants.ACTION);

		table.setVisibleColumns("fileName", "fileDescription", "uploadTime", "action");
		return table;
	}

	private void initData() {
		transferTypeContainer.addAll(itemService.findByGroup(ItemConstants.ITEM_INVOICE_REJECTED));

		List<User> users = userService.findByIsActived(true);

		operationUserContainer.addAll(users);
		for (User user : users) {
			operationUserValue.setItemCaption(user, user.getLastname() + user.getFirstname());
		}

		operationUserValue.setValue(getCurrentUser());
	}

	public void initData(Ladingbill ladingBillId) {
		this.bLTransfer = new BLTransfer();
		
		List<Ladingbill> blList = blMappingService.findByParentBL(ladingBillId);
		if(blList.size()>0){
			Ladingbill sellbl = blList.get(0);
			BLResourceMapping bl = bLResourceMappingService.findByLadingbill(sellbl);
			if (bl != null && bl.getContractResource() != null) {
				if (bl.getContractResource().getContract().getCounterpartyId() != null){
					counterparty = bl.getContractResource().getContract().getCounterpartyId();
					counterpartyValue.setValue(bl.getContractResource().getContract().getCounterpartyId().getCompanyCode());
				} else {
					counterpartyValue.setValue("");
				}
				transferRefValue.setValue(bl.getContractResource().getResourceRef());
			}
		}
		
		List<Ladingbill> ladingBillList = new ArrayList<>();
		ladingBillList.add(ladingBillId);
		
		addLading(ladingBillList);
	}
	
	public void initData(List<Ladingbill> ladingBillList) {
		this.bLTransfer = new BLTransfer();
		
		if (ObjectUtils.isEmpty(ladingBillList))
			return;
		
		List<Ladingbill> blList = blMappingService.findByParentBL(ladingBillList.get(0));
		if(blList.size()>0){
			Ladingbill sellbl = blList.get(0);
			BLResourceMapping bl = bLResourceMappingService.findByLadingbill(sellbl);
			if (bl != null && bl.getContractResource() != null) {
				if (bl.getContractResource().getContract().getCounterpartyId() != null){
					counterparty = bl.getContractResource().getContract().getCounterpartyId();
					counterpartyValue.setValue(bl.getContractResource().getContract().getCounterpartyId().getCompanyCode());
				} else {
					counterpartyValue.setValue("");
				}
			}
		}
		
		addLading(ladingBillList);
	}
	
	public Company getCounterparty() {
		return counterparty;
	}

	public List<BLTransferDetail> getbLTransferDetails() {
		return bLTransferDetails;
	}

	public void addFile(List<ContractEventFile> files) {
		for (ContractEventFile file : files) {
			BLTransferDetail bLTransferDetail = new BLTransferDetail();
			bLTransferDetail.setbLTransfer(bLTransfer);
			bLTransferDetail.setContractEventFile(file);
			bLTransferDetails.add(bLTransferDetail);
		}
		container.removeAllItems();
		container.addAll(bLTransferDetails);
	}

	private Table buildLBTable() {
		Table lbTable = new Table();
		lbTable.setWidth("100%");
		lbTable.setPageLength(3);
		lbTable.addStyleName("erp-table erp-table-striped");

		blTransferMappingContainer = new BeanItemContainer<>(BLTransferMapping.class);
		lbTable.setContainerDataSource(blTransferMappingContainer);

		lbTable.addGeneratedColumn("action", new ColumnGenerator() {

			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				BLTransferMapping blTransferMapping = (BLTransferMapping) itemId;
				HorizontalLayout btnLayout = new HorizontalLayout();
				ConfirmButton delete = new ConfirmButton(StringConstants.DELETE, StringConstants.CONFIRM_DELETE);
				delete.addStyleName("link erp-txt-blue");
				btnLayout.addComponent(delete);
				delete.addClickListener(e -> {

					blTransferMappingList.remove(blTransferMapping);
					deleteBLTransferMappingList.add(blTransferMapping);
					blTransferMappingContainer.removeItem(blTransferMapping);
				});
				return btnLayout;
			}
		});

		lbTable.addGeneratedColumn("ladingBillRef", new ColumnGenerator() {

			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				BLTransferMapping blTransferMapping = (BLTransferMapping) itemId;
				return new Label(blTransferMapping.getLadingBillId().getBlRef());
			}
		});

		lbTable.addGeneratedColumn("commodity", new ColumnGenerator() {

			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				BLTransferMapping blTransferMapping = (BLTransferMapping) itemId;
				if (blTransferMapping.getCommodity() == null)
					return null;
				else
					return new Label(blTransferMapping.getCommodity().getName());
			}
		});

		lbTable.addGeneratedColumn("vessel", new ColumnGenerator() {

			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				BLTransferMapping blTransferMapping = (BLTransferMapping) itemId;
				if (blTransferMapping.getVessel() == null)
					return null;
				else
					return new Label(blTransferMapping.getVessel());
			}
		});

		SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
		lbTable.addGeneratedColumn("issueDate", new ColumnGenerator() {

			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				BLTransferMapping blTransferMapping = (BLTransferMapping) itemId;
				if (blTransferMapping.getLadingBillId().getIssueDate() == null)
					return null;
				else
					return new Label(sdf.format(blTransferMapping.getLadingBillId().getIssueDate()));
			}
		});

		lbTable.addGeneratedColumn("weight", new ColumnGenerator() {

			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				BLTransferMapping blTransferMapping = (BLTransferMapping) itemId;
				if (blTransferMapping.getLadingBillId().getWeight() == null)
					return null;
				else
					return new Label(NumberUtils.numberToString(blTransferMapping.getLadingBillId().getWeight(), true));
			}
		});

		lbTable.addGeneratedColumn("dischargePort", new ColumnGenerator() {

			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				BLTransferMapping blTransferMapping = (BLTransferMapping) itemId;
				if (blTransferMapping.getLadingBillId().getDischargePort() == null)
					return null;
				else
					return new Label(blTransferMapping.getLadingBillId().getDischargePort().getName());
			}
		});

		lbTable.addGeneratedColumn("loadingPort", new ColumnGenerator() {

			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				BLTransferMapping blTransferMapping = (BLTransferMapping) itemId;
				if (blTransferMapping.getLadingBillId().getLoadingPort() == null)
					return null;
				else
					return new Label(blTransferMapping.getLadingBillId().getLoadingPort().getName());
			}
		});

		lbTable.setColumnHeader("ladingBillRef", StringConstants.LADING_BILL_REF);
		lbTable.setColumnHeader("commodity", StringConstants.COMMODITY);
		lbTable.setColumnHeader("vessel", StringConstants.Vessel);
		lbTable.setColumnHeader("issueDate", StringConstants.ISSUE_DATE);
		lbTable.setColumnHeader("weight", StringConstants.BL_WEIGHT);
		lbTable.setColumnHeader("dischargePort", StringConstants.BL_DISCHARGE_PORT);
		lbTable.setColumnHeader("loadingPort", StringConstants.LOADING_PORT);
		lbTable.setColumnHeader("action", StringConstants.ACTION);

		lbTable.setVisibleColumns("ladingBillRef", "commodity", "vessel", "issueDate", "weight", "dischargePort",
				"loadingPort", "action");

		return lbTable;
	}

	// 将选择的提单添加到提单信息table中
	public void addLading(List<Ladingbill> ladingBillList) {
		for (Ladingbill ladingbill : ladingBillList) {
			boolean has = false;
			
			for(BLTransferMapping blTransfer:blTransferMappingList) {
				if(blTransfer.getLadingBillId().getId().intValue() == ladingbill.getId().intValue()) {
					has = true;
					break;
				}
			}
			
			if(!has) {
				BLTransferMapping blTransferMapping = new BLTransferMapping();
				blTransferMapping.setLadingBillId(ladingbill);
				blTransferMapping.setBlTransferId(bLTransfer);
				
				if (ladingbill.getResource() != null) {
					blTransferMapping.setCommodity(commodityService.findById(ladingbill.getResource().getCommodityId()));
					blTransferMapping.setVessel(ladingbill.getResource().getShipName());
				}
				
				blTransferMappingList.add(blTransferMapping);
			}
		}

		blTransferMappingContainer.removeAllItems();
		blTransferMappingContainer.addAll(blTransferMappingList);
	}

	public List<BLTransferMapping> getBLTransferMapping() {
		return blTransferMappingList;

	}

	private User getCurrentUser() {
		return (User) VaadinSession.getCurrent().getAttribute(User.class.getName());
	}

}
