package com.bpt.ui.view.physical.Contract.transfer;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import javax.annotation.PostConstruct;

import org.activiti.engine.FormService;
import org.activiti.engine.RepositoryService;
import org.activiti.engine.repository.ProcessDefinition;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import com.bpt.configure.FtpSource;
import com.bpt.entity.BLTransfer;
import com.bpt.entity.BLTransferDetail;
import com.bpt.entity.BLTransferMapping;
import com.bpt.entity.Contract;
import com.bpt.entity.ContractEventFile;
import com.bpt.entity.Contractresource;
import com.bpt.entity.Item;
import com.bpt.entity.Ladingbill;
import com.bpt.entity.Letterofcredit;
import com.bpt.entity.User;
import com.bpt.service.BLTransferDetailService;
import com.bpt.service.BLTransferMappingService;
import com.bpt.service.BLTransferService;
import com.bpt.service.ContractresourceService;
import com.bpt.service.ItemService;
import com.bpt.service.LCResourceService;
import com.bpt.service.UserService;
import com.bpt.ui.component.MessageBox;
import com.bpt.ui.view.physical.Contract.ContractDetail;
import com.bpt.util.NotificationUtil;
import com.bpt.util.NumberUtils;
import com.bpt.util.StringUtils;
import com.constant.ItemConstants;
import com.constant.StringConstants;
import com.vaadin.data.util.BeanItemContainer;
import com.vaadin.server.FileDownloader;
import com.vaadin.server.StreamResource;
import com.vaadin.server.VaadinSession;
import com.vaadin.ui.AbstractSelect.ItemCaptionMode;
import com.vaadin.ui.Alignment;
import com.vaadin.ui.Button;
import com.vaadin.ui.Button.ClickEvent;
import com.vaadin.ui.Button.ClickListener;
import com.vaadin.ui.ComboBox;
import com.vaadin.ui.DateField;
import com.vaadin.ui.GridLayout;
import com.vaadin.ui.HorizontalLayout;
import com.vaadin.ui.Label;
import com.vaadin.ui.Panel;
import com.vaadin.ui.Table;
import com.vaadin.ui.Table.ColumnGenerator;
import com.vaadin.ui.TextArea;
import com.vaadin.ui.TextField;
import com.vaadin.ui.UI;
import com.vaadin.ui.VerticalLayout;
import com.vaadin.ui.Window;

@SuppressWarnings("serial")
@Component
@Scope("prototype")
public class AddBLTransferWindow extends Window {

	@Autowired
	private ItemService itemService;
	@Autowired
	private BLTransferService bLTransferService;
	@Autowired
	private BLTransferDetailService bLTransferDetailService;
	@Autowired
	private UserService userService;
	@Autowired
	private LCResourceService lCResourceService;
	@Autowired
	private ContractresourceService contractresourceService;
	@Autowired
	private BLTransferMappingService blTransferMappingService;
	@Autowired
	private ApplicationContext context;
	@Autowired
	private RepositoryService repositoryService;
	@Autowired
	private FormService formService;

	private TextField transferRefValue;
	private Label contractRefValue;
	private ComboBox paymentStageValue;
	private ComboBox importLCValue;
	private ComboBox exportLCValue;
	private ComboBox operationUserValue;
	private ComboBox finaceUserValue;
	private ComboBox transferTypeValue;
	private DateField sendDateValue;
	private TextField dhlNoValue;
	private TextArea notesValue;

	private BeanItemContainer<Item> paymentStageContainer;
	private BeanItemContainer<Letterofcredit> importLCContainer;
	private BeanItemContainer<Letterofcredit> exportLCContainer;
	private BeanItemContainer<User> operationUserContainer;
	private BeanItemContainer<User> finaceUserContainer;
	private BeanItemContainer<Item> transferTypeContainer;
	private BeanItemContainer<BLTransferDetail> container;
	private BeanItemContainer<BLTransferMapping> blTransferMappingContainer;
	private Button submit;
	private Button selectFile;
	private Button selectLBBtn;

	private SimpleDateFormat formater = new SimpleDateFormat("yyyy-MM-dd");

	private BLTransfer bLTransfer;
	private List<BLTransferDetail> bLTransferDetails = new ArrayList<>();
	private List<BLTransferDetail> deletedBLTransferDetails = new ArrayList<>();
	private List<BLTransferMapping> blTransferMappingList=new ArrayList<>();
	private List<BLTransferMapping> deleteBLTransferMappingList=new ArrayList<>();

	@PostConstruct
	private void init() {
		initUI();
		initEvent();
		initData();
	}

	// 提交后关闭
	private void commitAfter() {
		close();
		ContractDetail view = (ContractDetail) UI.getCurrent().getNavigator().getCurrentView();
		view.getTransferView().refresh();
	}

	private void initEvent() {
		//选择提单按钮
		selectLBBtn.addClickListener(e->{
			Window selectLbWindow=context.getBean(SelectLBwindow.class,this);
			UI.getCurrent().addWindow(selectLbWindow);
		});
		
        //选择附件按钮
		selectFile.addClickListener(e -> {
			Window window = context.getBean(SelectFileWindow.class, this);
			UI.getCurrent().addWindow(window);
		});

		//保存按钮
		submit.addClickListener(e -> {

			if (transferRefValue.getValue().trim().equals("")) {
				NotificationUtil.error("Ref No. can not be null!");
				return;
			}

			if (importLCValue.getValue() != null)
				bLTransfer.setImportLetterofcredit((Letterofcredit) importLCValue.getValue());

			if (exportLCValue.getValue() != null)
				bLTransfer.setExportLetterofcredit((Letterofcredit) exportLCValue.getValue());

			if (finaceUserValue.getValue() != null)
				bLTransfer.setFinaceUser((User) finaceUserValue.getValue());

			if (operationUserValue.getValue() != null)
				bLTransfer.setOperationUser((User) operationUserValue.getValue());
			
			//paymentmethod 取合同的payment term
            if(bLTransfer.getContract().getPaymentTermId()!=null)
			    bLTransfer.setPaymentMethod(bLTransfer.getContract().getPaymentTermId());
            
            //如果合同paymnet term是tt保存后状态为pending approve
            //如果合同paymnet term是L/C保存后状态为approved
            Item status=new Item();
            if(bLTransfer.getContract().getPaymentTermId().getId()==ItemConstants.ITEM_PAYMENT_TT){
            	status.setId(ItemConstants.ITEM_LB_PENDING_APPROVE);
                bLTransfer.setStatus(status);
            }else if(bLTransfer.getContract().getPaymentTermId().getId()==ItemConstants.ITEM_PAYMENT_LC){
            	status.setId(ItemConstants.ITEM_LB_APPROVED);
                bLTransfer.setStatus(status);
            }
            	            			
			if (paymentStageValue.getValue() != null)
				bLTransfer.setPaymentStage((Item) paymentStageValue.getValue());

			if (transferTypeValue.getValue() != null)
				bLTransfer.setTransferType((Item) transferTypeValue.getValue());

			bLTransfer.setDhlNo(dhlNoValue.getValue());
			bLTransfer.setTransferRef(transferRefValue.getValue());
			bLTransfer.setSendDate(sendDateValue.getValue());
			
			bLTransfer.setNotes(notesValue.getValue());
			
			if (bLTransfer.getId() == null) {
				bLTransfer.setCreateUser(getCurrentUser());
				bLTransfer.setCreateDate(new Date());
			}

			bLTransferService.save(bLTransfer);
			
            if(bLTransfer.getContract().getPaymentTermId().getId()==ItemConstants.ITEM_PAYMENT_TT){
            	status.setId(ItemConstants.ITEM_LB_PENDING_APPROVE);
                bLTransfer.setStatus(status);
				ProcessDefinition processDefintition = repositoryService.createProcessDefinitionQuery()
						.processDefinitionKey("BLTransferConfirm").latestVersion().singleResult();
				Map<String, String> variables = new HashMap<String, String>();
				variables.put("costCenter", bLTransfer.getContract().getCostCenter().getCostCenterCode());
				variables.put("eventType", "BLTransfer");
				variables.put("eventAction", "Submit");
				variables.put("eventUser", getCurrentUser().getUserid());
				variables.put("eventId", new Integer(bLTransfer.getId()).toString());
				
				formService.submitStartFormData(processDefintition.getId(), variables);			
            }

			for(BLTransferMapping blTransferMapping:deleteBLTransferMappingList){
				if(blTransferMapping.getId()!=null){
					blTransferMappingService.delete(blTransferMapping);
				}				
			}
            //保存提单与转单匹配信息
			for(BLTransferMapping blTransferMapping:blTransferMappingList){
				blTransferMappingService.save(blTransferMapping);				
			}
               
			for (BLTransferDetail bLTransferDetail : deletedBLTransferDetails) {
				if (bLTransferDetail.getId() != null)
					bLTransferDetailService.delete(bLTransferDetail);
			}
			
			for (BLTransferDetail bLTransferDetail : bLTransferDetails) {
				bLTransferDetailService.save(bLTransferDetail);
			}

			commitAfter();
		});

	}

	private GridLayout buildGridLayout() {
		// 表单布局
		GridLayout gridLayout = new GridLayout(4, 6);
		gridLayout.setWidth("100%");
		gridLayout.setSpacing(true);
		gridLayout.addStyleName("erp-form");

		// 编号
		Label transferRefLabel = new Label(StringConstants.BLTRANSFER_REF);
		gridLayout.addComponent(transferRefLabel, 0, 0);
		transferRefValue = new TextField();
		transferRefValue.setRequired(true);
		gridLayout.addComponent(transferRefValue, 1, 0);

		// 合同号
		Label contractRefLabel = new Label(StringConstants.CONTRACT_REF);
		gridLayout.addComponent(contractRefLabel, 2, 0);
		contractRefValue = new Label();
		gridLayout.addComponent(contractRefValue, 3, 0);

		// 付款阶段
		Label paymentStageLabel = new Label(StringConstants.PAYMEHT_STAGE);
		gridLayout.addComponent(paymentStageLabel, 0, 1);
		paymentStageContainer = new BeanItemContainer<Item>(Item.class);
		paymentStageValue = new ComboBox();
		paymentStageValue.setContainerDataSource(paymentStageContainer);
		paymentStageValue.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		paymentStageValue.setItemCaptionPropertyId("name");
		gridLayout.addComponent(paymentStageValue, 1, 1);

		// 进口LC
		Label importLCLabel = new Label(StringConstants.IMPORT_LC_NO);
		gridLayout.addComponent(importLCLabel, 2, 1);
		importLCContainer = new BeanItemContainer<Letterofcredit>(Letterofcredit.class);
		importLCValue = new ComboBox();
		importLCValue.setContainerDataSource(importLCContainer);
		importLCValue.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		importLCValue.setItemCaptionPropertyId("lcReference");
		gridLayout.addComponent(importLCValue, 3, 1);

		// 出口LC
		Label exportLCLabel = new Label(StringConstants.EXPORT_LC_NO);
		gridLayout.addComponent(exportLCLabel, 0, 2);
		exportLCContainer = new BeanItemContainer<Letterofcredit>(Letterofcredit.class);
		exportLCValue = new ComboBox();
		exportLCValue.setContainerDataSource(exportLCContainer);
		exportLCValue.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		exportLCValue.setItemCaptionPropertyId("lcReference");
		gridLayout.addComponent(exportLCValue, 1, 2);

		// 操作人员
		Label operationUserLabel = new Label(StringConstants.OPERATION_USER);
		gridLayout.addComponent(operationUserLabel, 2, 2);
		operationUserContainer = new BeanItemContainer<User>(User.class);
		operationUserValue = new ComboBox();
		operationUserValue.setContainerDataSource(operationUserContainer);
		operationUserValue.setItemCaptionMode(ItemCaptionMode.EXPLICIT);
		gridLayout.addComponent(operationUserValue, 3, 2);

		// 操作人员
		Label finaceUserLabel = new Label(StringConstants.FINACE_USER);
		gridLayout.addComponent(finaceUserLabel, 0, 3);
		finaceUserContainer = new BeanItemContainer<User>(User.class);
		finaceUserValue = new ComboBox();
		finaceUserValue.setContainerDataSource(finaceUserContainer);
		finaceUserValue.setItemCaptionMode(ItemCaptionMode.EXPLICIT);
		gridLayout.addComponent(finaceUserValue, 1, 3);

		// 发送日期
		Label sendDateLabel = new Label(StringConstants.SEND_DATE);
		gridLayout.addComponent(sendDateLabel, 2, 3);
		sendDateValue = new DateField();
		gridLayout.addComponent(sendDateValue, 3, 3);

		// 类型
		Label transferTypeLabel = new Label(StringConstants.TRANSFER_TYPE);
		gridLayout.addComponent(transferTypeLabel, 0, 4);
		transferTypeContainer = new BeanItemContainer<Item>(Item.class);
		transferTypeValue = new ComboBox();
		transferTypeValue.setContainerDataSource(transferTypeContainer);
		transferTypeValue.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		transferTypeValue.setItemCaptionPropertyId("name");
		gridLayout.addComponent(transferTypeValue, 1, 4);

		// dhl_no
		Label dhlNoLabel = new Label(StringConstants.DHL_NO);
		gridLayout.addComponent(dhlNoLabel, 2, 4);
		dhlNoValue = new TextField();
		gridLayout.addComponent(dhlNoValue, 3, 4);
		
		// notes
		Label notesLabel = new Label(StringConstants.Notes);
		gridLayout.addComponent(notesLabel, 0, 5);
		notesValue = new TextArea();
		notesValue.setHeight("60px");
		notesValue.setWidth("100%");
		gridLayout.addComponent(notesValue, 1, 5, 3, 5);
		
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
		//选择提单按钮
		selectLBBtn=new Button(StringConstants.Select_LadingBill);
		selectLBBtn.addStyleName("erp-btn erp-primary");
		mainLayout.addComponents(selectLBBtn);
		//提单信息table
		Table lbTable=buildLBTable();
		mainLayout.addComponents(lbTable);		
        //选择附件按钮
		selectFile = new Button(StringConstants.CHOOSE_FILE);
		selectFile.addStyleName("erp-btn erp-primary");
		mainLayout.addComponents(selectFile);
        //附件信息显示table
		Table table = buildTable();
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
				Button delete = new Button(StringConstants.DELETE);
				delete.addStyleName("link erp-txt-blue");
				btnLayout.addComponent(delete);
				delete.addClickListener(e -> {
					MessageBox box = new MessageBox();
					box.setBtnDeleteIcon();
					box.setInfo("Do You Want to delete this File?");
					box.setYesBtnEvent(new ClickListener() {
						
						@Override
						public void buttonClick(ClickEvent event) {
							// 保存的提示确认框
							box.close();
							bLTransferDetails.remove(bLTransferDetail);
							deletedBLTransferDetails.add(bLTransferDetail);
							container.removeItem(bLTransferDetail);							
						}
					});
					
					box.setNoBtnEvent(new ClickListener() {
						
						@Override
						public void buttonClick(ClickEvent event) {
							box.close();							
						}						
					});
					UI.getCurrent().addWindow(box);
				});

				Button download = new Button(StringConstants.DOWNLOAD);
				download.addStyleName("link");
				ContractEventFile contractEventFile = bLTransferDetail.getContractEventFile();
				// 为组件绑定下载事件
				String oldname = contractEventFile.getFileName();
				String newName = contractEventFile.getFileLocation();
				FileDownloader fileDownloader = new FileDownloader(
						new StreamResource(context.getBean(FtpSource.class, newName), oldname));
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
		paymentStageContainer.addAll(itemService.findByGroup(ItemConstants.ITEM_INVOICE_APPROVED));
		transferTypeContainer.addAll(itemService.findByGroup(ItemConstants.ITEM_INVOICE_REJECTED));

		List<User> users = userService.findByIsActived(true);

		operationUserContainer.addAll(users);
		finaceUserContainer.addAll(users);
		for (User user : users) {
			operationUserValue.setItemCaption(user, user.getLastname() + user.getFirstname());
			finaceUserValue.setItemCaption(user, user.getLastname() + user.getFirstname());
		}

	}

	public void initData(BLTransfer bLTransfer) {
		this.bLTransfer = bLTransfer;

		// 初始化主项
		Set<Letterofcredit> tempLetterofcredit = new HashSet<>();
		List<Contractresource> contractresources = contractresourceService.findByContract(bLTransfer.getContract());
		for (Contractresource contractresource : contractresources)
			tempLetterofcredit.addAll(lCResourceService.findLCByResource(contractresource));
		importLCContainer.addAll(tempLetterofcredit);
		exportLCContainer.addAll(lCResourceService.findLCByContract(bLTransfer.getContract()));

		if (bLTransfer.getTransferRef() != null)
			transferRefValue.setValue(bLTransfer.getTransferRef());
		if (bLTransfer.getDhlNo() != null)
			dhlNoValue.setValue(bLTransfer.getDhlNo());

		contractRefValue.setValue(bLTransfer.getContract().getContractId());
		importLCValue.setValue(bLTransfer.getImportLetterofcredit());
		exportLCValue.setValue(bLTransfer.getExportLetterofcredit());
		finaceUserValue.setValue(bLTransfer.getFinaceUser());
		operationUserValue.setValue(bLTransfer.getOperationUser());
		paymentStageValue.setValue(bLTransfer.getPaymentStage());
		transferTypeValue.setValue(bLTransfer.getTransferType());
		sendDateValue.setValue(bLTransfer.getSendDate());
		
		notesValue.setValue(StringUtils.ObjectToString(bLTransfer.getNotes()));

		// 初始化子项(附件信息表格)
		if (bLTransfer.getId() != null){
			bLTransferDetails.addAll(bLTransferDetailService.findByBLTransfer(bLTransfer));
		}
		container.addAll(bLTransferDetails);
		
		//提单信息表格初始化
		if(bLTransfer.getId()!=null){
			blTransferMappingList.addAll(blTransferMappingService.findByBLTransferMapping(bLTransfer));
		}
		blTransferMappingContainer.addAll(blTransferMappingList);
	}

	public Contract getContract() {
		return bLTransfer.getContract();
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
	
	private Table buildLBTable(){
		Table lbTable=new Table();
		lbTable.setWidth("100%");
		lbTable.setPageLength(3);
		lbTable.addStyleName("erp-table erp-table-striped");
		
		blTransferMappingContainer=new BeanItemContainer<>(BLTransferMapping.class);
		lbTable.setContainerDataSource(blTransferMappingContainer);
		
		lbTable.addGeneratedColumn("action", new ColumnGenerator() {

			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				BLTransferMapping blTransferMapping = (BLTransferMapping) itemId;
				HorizontalLayout btnLayout = new HorizontalLayout();
				Button delete = new Button(StringConstants.DELETE);
				delete.addStyleName("link erp-txt-blue");
				btnLayout.addComponent(delete);
				delete.addClickListener(e -> {
					MessageBox box = new MessageBox();
					box.setBtnDeleteIcon();
					box.setInfo("Do You Want to delete this LadingBill?");
					box.setYesBtnEvent(new ClickListener() {
						
						@Override
						public void buttonClick(ClickEvent event) {
							// 保存的提示确认框
							box.close();
							blTransferMappingList.remove(blTransferMapping);
							deleteBLTransferMappingList.add(blTransferMapping);
							blTransferMappingContainer.removeItem(blTransferMapping);
						}
					});
						box.setNoBtnEvent(new ClickListener() {
							
							@Override
							public void buttonClick(ClickEvent event) {
								box.close();							
							}						
						});
						UI.getCurrent().addWindow(box);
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
				if(blTransferMapping.getCommodity()==null)
					return null;
				else
				    return new Label(blTransferMapping.getCommodity().getName());
			}
		});
		
		lbTable.addGeneratedColumn("vessel", new ColumnGenerator() {

			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				BLTransferMapping blTransferMapping = (BLTransferMapping) itemId;
				if(blTransferMapping.getVessel()==null)
					return null;
				else
				    return new Label(blTransferMapping.getVessel().getName());
			}
		});
		
		SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
		lbTable.addGeneratedColumn("issueDate", new ColumnGenerator() {

			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				BLTransferMapping blTransferMapping = (BLTransferMapping) itemId;
				if(blTransferMapping.getLadingBillId().getIssueDate()==null)
					return null;
				else
				    return new Label(sdf.format(blTransferMapping.getLadingBillId().getIssueDate()));
			}
		});
		
		lbTable.addGeneratedColumn("weight", new ColumnGenerator() {

			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				BLTransferMapping blTransferMapping = (BLTransferMapping) itemId;	
				if(blTransferMapping.getLadingBillId().getWeight()==null)
					return null;
				else
				    return new Label(NumberUtils.numberToString(blTransferMapping.getLadingBillId().getWeight(), true));
			}
		});
		
		lbTable.addGeneratedColumn("dischargePort", new ColumnGenerator() {

			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				BLTransferMapping blTransferMapping = (BLTransferMapping) itemId;	
				if(blTransferMapping.getLadingBillId().getDischargePort()==null)
					return null;
				else
				    return new Label(blTransferMapping.getLadingBillId().getDischargePort().getName());
			}
		});

		
		lbTable.addGeneratedColumn("loadingPort", new ColumnGenerator() {

			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				BLTransferMapping blTransferMapping = (BLTransferMapping) itemId;	
				if(blTransferMapping.getLadingBillId().getLoadingPort()==null)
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


		lbTable.setVisibleColumns("ladingBillRef", "commodity", "vessel","issueDate","weight","dischargePort","loadingPort","action");
		
		return lbTable;		
	}
	
	//将选择的提单添加到提单信息table中
	public void addLading(List<Ladingbill> ladingBillList){
		for(Ladingbill ladingbill:ladingBillList){
			BLTransferMapping blTransferMapping=new BLTransferMapping();
			blTransferMapping.setLadingBillId(ladingbill);
			blTransferMapping.setBlTransferId(bLTransfer);
			
			if (ladingbill.getResource() != null)
				blTransferMapping.setCommodity(ladingbill.getResource().getCommodity());
			blTransferMapping.setVessel(ladingbill.getVessel());
			
			blTransferMappingList.add(blTransferMapping);			
		}		
		
		blTransferMappingContainer.removeAllItems();
		blTransferMappingContainer.addAll(blTransferMappingList);	
	}
	
	public List<BLTransferMapping> getBLTransferMapping(){
		return blTransferMappingList;
		
	}
	
	private User getCurrentUser() {
		return (User) VaadinSession.getCurrent().getAttribute(User.class.getName());
	}
	
}
