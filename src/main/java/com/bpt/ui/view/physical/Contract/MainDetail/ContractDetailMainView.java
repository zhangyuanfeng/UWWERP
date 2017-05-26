package com.bpt.ui.view.physical.Contract.MainDetail;

import java.sql.Timestamp;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.StringTokenizer;
import java.util.regex.Pattern;

import org.activiti.engine.FormService;
import org.activiti.engine.RepositoryService;
import org.activiti.engine.RuntimeService;
import org.activiti.engine.TaskService;
import org.activiti.engine.repository.ProcessDefinition;
import org.activiti.engine.runtime.ProcessInstance;
import org.activiti.engine.task.Task;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.bpt.configure.FtpSource;
import com.bpt.entity.Company;
import com.bpt.entity.CompanyTeam;
import com.bpt.entity.Contract;
import com.bpt.entity.ContractAmend;
import com.bpt.entity.ContractEventFile;
import com.bpt.entity.ContractInvoice;
import com.bpt.entity.ContractPayment;
import com.bpt.entity.ContractResourcePrice;
import com.bpt.entity.ContractResourcePriceAmend;
import com.bpt.entity.ContractShipmentEvent;
import com.bpt.entity.ContractStatus;
import com.bpt.entity.Contractresource;
import com.bpt.entity.ContractresourceAmend;
import com.bpt.entity.Item;
import com.bpt.entity.ItemGroup;
import com.bpt.entity.PriceIndex;
import com.bpt.entity.ResourceComponent;
import com.bpt.entity.ResourcePriceQp;
import com.bpt.entity.ResourcePriceQpAmend;
import com.bpt.entity.User;
import com.bpt.service.CompanyService;
import com.bpt.service.ContractAmendService;
import com.bpt.service.ContractEventFileService;
import com.bpt.service.ContractResourcePriceAmendService;
import com.bpt.service.ContractInvoiceService;
import com.bpt.service.ContractPaymentService;
import com.bpt.service.ContractService;
import com.bpt.service.ContractShipmentEventService;
import com.bpt.service.ContractStatusService;
import com.bpt.service.ContractresourceAmendService;
import com.bpt.service.ContractresourcePriceService;
import com.bpt.service.ContractresourceService;
import com.bpt.service.ItemService;
import com.bpt.service.PortService;
import com.bpt.service.PriceIndexService;
import com.bpt.service.ResourceComponentPenaltyService;
import com.bpt.service.ResourceComponentService;
import com.bpt.service.ResourcePriceQPService;
import com.bpt.service.ResourcePriceQpAmendService;
import com.bpt.service.UserMemeberService;
import com.bpt.service.UserService;
import com.bpt.ui.component.ERPPanel;
import com.bpt.ui.component.MessageBox;
import com.bpt.ui.view.physical.Contract.ContractView;
import com.bpt.util.FtpFileReceiver;
import com.bpt.util.NotificationUtil;
import com.bpt.util.NumberUtils;
import com.bpt.util.ObjectUtils;
import com.bpt.util.StringUtils;
import com.constant.ItemConstants;
import com.constant.StringConstants;
import com.vaadin.data.Validator.InvalidValueException;
import com.vaadin.data.util.BeanItemContainer;
import com.vaadin.data.validator.RegexpValidator;
import com.vaadin.data.validator.StringLengthValidator;
import com.vaadin.server.FileDownloader;
import com.vaadin.server.FontAwesome;
import com.vaadin.server.StreamResource;
import com.vaadin.server.VaadinSession;
import com.vaadin.shared.ui.label.ContentMode;
import com.vaadin.spring.annotation.UIScope;
import com.vaadin.ui.AbstractSelect.ItemCaptionMode;
import com.vaadin.ui.Alignment;
import com.vaadin.ui.Button;
import com.vaadin.ui.CheckBox;
import com.vaadin.ui.ComboBox;
import com.vaadin.ui.CssLayout;
import com.vaadin.ui.CustomComponent;
import com.vaadin.ui.DateField;
import com.vaadin.ui.GridLayout;
import com.vaadin.ui.HorizontalLayout;
import com.vaadin.ui.Label;
import com.vaadin.ui.OptionGroup;
import com.vaadin.ui.Panel;
import com.vaadin.ui.Table;
import com.vaadin.ui.Table.ColumnGenerator;
import com.vaadin.ui.TextArea;
import com.vaadin.ui.TextField;
import com.vaadin.ui.UI;
import com.vaadin.ui.Upload;
import com.vaadin.ui.Upload.SucceededEvent;
import com.vaadin.ui.Upload.SucceededListener;
import com.vaadin.ui.Window.CloseEvent;
import com.vaadin.ui.Window.CloseListener;
import com.vaadin.ui.VerticalLayout;

@SuppressWarnings("serial")
@Component
@UIScope
public class ContractDetailMainView extends CustomComponent {

	private VerticalLayout mainInfoLayout;

	private ApplicationContext context;

	private Contract contract;

	// Amend的合同
	private ContractAmend amendContract;

	// amend的操作服务类
	private ContractAmendService contractAmendService;

	private ContractService contractService;

	private ItemService itemService;

	private CompanyService companyService;

	private UserService userService;

	private PortService portService;

	private TaskService taskService;
	
	private RuntimeService runtimeService;

	private ContractresourceService contractresourceService;

	private ContractresourceAmendService contractresourceAmendService;

	private ResourcePriceQPService resourcePriceQPService;

	private ContractresourcePriceService contractresourcePriceService;

	private ContractResourcePriceAmendService contractResourcePriceAmendService;

	private ResourcePriceQpAmendService resourcePriceQpAmendService;

	private ResourceComponentService resourceComponentService;

	private ResourceComponentPenaltyService resourceComponentPenaltyService;

	private ContractShipmentEventService contractShipmentEventService;

	private PriceIndexService priceComponentService;

	private VerticalLayout commodityLayout;

	private HorizontalLayout operation;

	private Set<ContractEventFile> contractEventFileList = new HashSet<ContractEventFile>();

	private Label refName;
	private Label additionalRemarksLabel;
	private Label strategyLabel;
	private Label paymentTermsRemarksLabel;
	private Label ciqDueDateLabel;
	private Label offerConfirmationDate;
	private Label createDate;
	private Label status;
	private Label offerCounterparty;
	private Label role;
	private Label contractDate;
	private Label contractType;
	private Label LongTermAmount;
	private Label longTermAmount;
	private Label counterparty;
	private Label scounterparty;
	private Label trader;
	private Label costCenter;
	private Label operationUser;
	private Label icounterparty;
	private Label broker;
	private Label counterpartyRef;
	private Label paymentTerm;
	private Label regardCounterparty;
	private Label paymentDueDate;
	private Button Edit;
	private Label Scounterparty;

	private Button amend;
	private Button amendCancel;
	// 提交amend以后的合同
	private Button amendPost;
	private Button Cancel;
	private Button ConSubmit;
	private Button ConCancel;
	private Button Submit;
	private Button commAdd;
	private Button restoreSubmit;
	private Button StatusSigned;
	private Button StatusFulfilled;
	private Button StatusClosed;
	private Button cancelPost;
	private Upload upload;
	private OptionGroup roleValue;
	private DateField contractDateValue;
	private ComboBox contractTypeValue;
	private TextField longTermAmountTxt;
	private ComboBox CounterpartyValue;
	private ComboBox ICounterpartyValue;
	private ComboBox SCounterpartyValue;
	private ComboBox TraderValue;
	private ComboBox OperationUserValue;
	private ComboBox BrokerValue;
	private TextField CounterpartyRefValue;
	private ComboBox PaymentTermsValue;
	private ComboBox regardCounterpartyValue;
	private ComboBox paymentDueDatePre;
	private TextField paymentDueDateTxt;
	private ComboBox TeamValue;
	private Label statusValue;
	private ComboBox offerCounterpartyValue;
	private DateField offerConfirmationDateValue;
	private DateField createDateValue;
	private DateField paymentDueDateDte;
	private TextField ciqDueDateValue;
	private TextArea paymentTermsRemarksValue;
	// private TextArea strategyValue;
	private TextArea additionalRemarksValue;
	private Label PaymentDueDate;

	private AddCommodityWindow addShipPartyWindow;
	private UserMemeberService userMemeberService;
	private BeanItemContainer<CompanyTeam> TeamContainer;

	@Autowired
	private RepositoryService repositoryService;

	@Autowired
	private FormService formService;

	@Autowired
	private UserMemeberService userMemberService;

	@Autowired
	private ContractStatusService contractStatusService;

	@Autowired
	private ContractInvoiceService contractInvoiceService;
	@Autowired
	private ContractPaymentService contractPaymentService;

	// 主信息容器
	private ERPPanel mainInfoPanel;

	private FtpSource ftpSource;

	private ContractEventFileService contractEventFileService;

	private BeanItemContainer contractEventFileContainer;

	private Table table;

	public ContractDetailMainView(@Autowired ApplicationContext context) {

		this.context = context;
		contract = new Contract();

		contractService = context.getBean(ContractService.class);
		itemService = context.getBean(ItemService.class);
		contractresourceService = context.getBean(ContractresourceService.class);
		resourcePriceQPService = context.getBean(ResourcePriceQPService.class);
		contractresourcePriceService = context.getBean(ContractresourcePriceService.class);
		resourceComponentService = context.getBean(ResourceComponentService.class);
		companyService = context.getBean(CompanyService.class);
		userService = context.getBean(UserService.class);
		portService = context.getBean(PortService.class);
		userMemeberService = context.getBean(UserMemeberService.class);
		contractShipmentEventService = context.getBean(ContractShipmentEventService.class);
		contractEventFileService = context.getBean(ContractEventFileService.class);
		taskService = context.getBean(TaskService.class);
		runtimeService = context.getBean(RuntimeService.class);
		contractAmendService = context.getBean(ContractAmendService.class);
		contractresourceAmendService = context.getBean(ContractresourceAmendService.class);

		contractResourcePriceAmendService = context.getBean(ContractResourcePriceAmendService.class);

		resourcePriceQpAmendService = context.getBean(ResourcePriceQpAmendService.class);
		priceComponentService = context.getBean(PriceIndexService.class);
		contractInvoiceService = context.getBean(ContractInvoiceService.class);
		contractPaymentService = context.getBean(ContractPaymentService.class);
		resourceComponentPenaltyService = context.getBean(ResourceComponentPenaltyService.class);

		setCaption(StringConstants.Main);

		Panel panel = new Panel();
		panel.addStyleName("erp-p-0 erp-nobackground erp-noshadow erp-noborder");
		// 主布局
		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.setSizeFull();
		// mainLayout.setWidth("100%");
		mainLayout.addStyleName("erp-box-block erp-p-15");

		// 主信息布局
		mainInfoLayout = new VerticalLayout();
		// 初始化页面布局用Label显示
		buildMainInfo();
		mainInfoLayout.setWidth("100%");
		mainInfoLayout.setSpacing(true);
		mainLayout.addComponent(mainInfoLayout);

		operation = new HorizontalLayout();

		mainLayout.addComponent(operation);

		// 恢复合同
		restoreSubmit = new Button(StringConstants.Recover_Contract);
		restoreSubmit.addStyleName("erp-btn erp-primary");
		mainInfoPanel.addHeaderComponents(restoreSubmit);

		operation.setWidth("100%");

		// 右边的上传文件文件布局
		VerticalLayout rightlayout = new VerticalLayout();
		rightlayout.setSpacing(true);

		Label filename = new Label(StringConstants.Attachment_upload);

		FtpFileReceiver receiver = new FtpFileReceiver();

		upload = new Upload(null, receiver);
		upload.addStyleName("erp-primary");

		upload.setEnabled(false);

		/*
		 * ZCX 文件表格展示
		 */
		table = new Table();
		table.addStyleName("erp-table erp-table-striped");
		table.setWidth("100%");

		// 配置文件列表
		contractEventFileContainer = new BeanItemContainer<ContractEventFile>(ContractEventFile.class);
		table.setContainerDataSource(contractEventFileContainer);
		table.setColumnHeader("fileName", StringConstants.FILE_NAME);
		table.setColumnHeader("attachmentType", StringConstants.Attachment_Type);
		table.setColumnHeader("upLoadUser", StringConstants.UpLoad_User);
		table.setColumnHeader("uploadTime", StringConstants.File_Upload_Time);
		table.setColumnHeader("action", StringConstants.ACTION);
		// 附件类型
		table.addGeneratedColumn("attachmentType", new ColumnGenerator() {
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
				// 如果数据库该附件类型已存入，则取出
				typeBox.setValue(contractEventFile.getAttachmentType());
				// 附件类型为contract draft
				// 的不允许修改，防止操作员直接将draft改为sign(合同由comfirm转为sign时,必须有sign类型附件)
				if (contractEventFile.getAttachmentType() != null) {
					if (contractEventFile.getAttachmentType().getId() == ItemConstants.ITWM_ATTACHMENT_Contract_Draft) {
						typeBox.setEnabled(false);
					} else {
						typeBox.setEnabled(true);
					}
				}
				// ComboBox的值改变时间
				typeBox.addValueChangeListener(e -> {
					contractEventFile.setAttachmentType((Item) typeBox.getValue());
					contractEventFileService.save(contractEventFile);
				});

				return typeBox;

			}
		});
		table.addGeneratedColumn("upLoadUser", new ColumnGenerator() {
			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				ContractEventFile contractEventFile = (ContractEventFile) itemId;
				if (contractEventFile.getUpLoadUser() == null)
					return null;
				else
					return new Label(contractEventFile.getUpLoadUser().getUserid());
			}
		});

		table.addGeneratedColumn("action", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				ContractEventFile contractEventFile = (ContractEventFile) itemId;
				HorizontalLayout operationLayout = new HorizontalLayout();
				// Download Button
				Button downloadButton = new Button(FontAwesome.DOWNLOAD);
				String oldname = contractEventFile.getFileName();
				String newName = contractEventFile.getFileLocation();
				FileDownloader fileDownloader = new FileDownloader(
						new StreamResource(context.getBean(FtpSource.class, newName), oldname));
				fileDownloader.extend(downloadButton);

				// Delete Button
				Button deleteBtn = new Button(FontAwesome.TRASH_O);
				deleteBtn.addClickListener(e -> {
					// 删除的弹窗
					UI.getCurrent().addWindow(buildDeleteFileMessageBox(contractEventFile));
				});
				operationLayout.addComponents(downloadButton, deleteBtn);

				// 只有草稿或者拒绝的合同状态能够删除附件，其他时候只能下载
				if (contractEventFile.getContractShipmentEvent().getContract().getStatusId()
						.getId() == ItemConstants.CONTRACT_STATUS_ContractDraft
						|| contractEventFile.getContractShipmentEvent().getContract().getStatusId()
								.getId() == ItemConstants.CONTRACT_STATUS_ContractRejected) {
					deleteBtn.setVisible(true);
				} else {
					deleteBtn.setVisible(false);
				}

				if (contractEventFile.getContractShipmentEvent().getContract().getStatusId()
						.getId() == ItemConstants.CONTRACT_STATUS_ContractPosted)
					deleteBtn.setVisible(false);

				return operationLayout;
			}
		});

		table.setVisibleColumns("fileName", "attachmentType", "upLoadUser", "uploadTime", "action");

		rightlayout.addComponents(filename, upload, table);

		// 点击上传
		ftpSource = context.getBean(FtpSource.class, receiver);
		upload.addSucceededListener(new SucceededListener() {
			@Override
			public void uploadSucceeded(SucceededEvent event) {
				// create object
				ContractEventFile contractEventFile = new ContractEventFile();
				contractEventFile.setFileName(receiver.getOldName());
				contractEventFile.setFileLocation(receiver.getNewName());
				contractEventFile.setUploadTime(new Date());
				contractEventFile.setEventLinkType("Contract");
				contractEventFile.setUpLoadUser(getCurrentUser());
				contractEventFile.setEventLinkId(contract.getId());
				if (!contractEventFile.getFileName().equals("") && contractEventFile.getFileName() != null) {
					ftpSource.uploadFileFtp();
					Item contractEvent = new Item();
					contractEvent.setId(ItemConstants.ITEM_CONTRACT);

					ContractShipmentEvent contractShipEvent = contractShipmentEventService
							.findByContractAndEventId(contract, contractEvent);
					contractEventFile.setContractShipmentEvent(contractShipEvent);
					contractEventFileList.clear();
					contractEventFileList.add(contractEventFile);
					contractShipmentEventService.save(contractShipEvent, contractEventFileList);
					contractEventFileContainer.removeAllItems();
					contractEventFileList.clear();
					contractEventFileList = contractEventFileService.findByContractShipmentEvent(contractShipEvent);
					contractEventFileContainer.addAll(contractEventFileList);
					table.setPageLength(table.getItemIds().size());
				} else {
					NotificationUtil.error("Please select the correct file upload ");
				}

			}
		});

		mainLayout.addComponent(rightlayout);

		/*
		 * Edit = new Button("Edit"); Edit.addStyleName("erp-btn erp-primary");
		 * //operation.addComponent(Edit);
		 * //operation.setComponentAlignment(Edit, Alignment.MIDDLE_LEFT);
		 * 
		 * Edit.addClickListener(e -> { buildEditMainInfo(); });
		 */

		// 主信息布局
		commodityLayout = new VerticalLayout();
		commodityLayout.setWidth("100%");
		// commodityLayout.setCaption("Commodity");
		commodityLayout.setSpacing(true);

		mainLayout.addComponent(commodityLayout);

		VerticalLayout footLayout = new VerticalLayout();
		footLayout.setWidth("100%");
		footLayout.setHeight("5%");

		// 编辑主信息
		Edit = new Button(StringConstants.EDIT_CONTRACT);
		Edit.addStyleName("erp-btn erp-primary");
		// operation.addComponent(Edit);
		// operation.setComponentAlignment(Edit, Alignment.MIDDLE_LEFT);
		mainInfoPanel.addHeaderComponents(Edit);

		// Amend主信息
		amend = new Button(StringConstants.Amend_Contract_Detail);
		amend.addStyleName("erp-btn erp-primary");
		// operation.addComponent(Edit);
		// operation.setComponentAlignment(Edit, Alignment.MIDDLE_LEFT);
		mainInfoPanel.addHeaderComponents(amend);

		amendCancel = new Button(StringConstants.Amend_Cancel);
		amendCancel.addStyleName("erp-btn erp-primary");
		mainInfoPanel.addHeaderComponents(amendCancel);

		// Amend合同提交审批
		amendPost = new Button("Amend Post");
		amendPost.addStyleName("erp-btn erp-primary");
		mainInfoPanel.addHeaderComponents(amendPost);

		// 提交主信息
		ConSubmit = new Button(StringConstants.SUBMIT_CONTRACT);
		ConSubmit.addStyleName("erp-btn erp-primary");
		// operation.addComponent(ConSubmit);
		// operation.setComponentAlignment(ConSubmit, Alignment.MIDDLE_CENTER);
		mainInfoPanel.addHeaderComponents(ConSubmit);

		ConCancel = new Button(StringConstants.Contract_Cancel);
		ConCancel.addStyleName("erp-btn erp-primary");
		mainInfoPanel.addHeaderComponents(ConCancel);
		
		cancelPost = new Button(StringConstants.Cancel_Post);
		cancelPost.addStyleName("erp-btn erp-primary");
		mainInfoPanel.addHeaderComponents(cancelPost);

		StatusSigned = new Button(StringConstants.Contract_Sign);
		StatusSigned.addStyleName("erp-btn erp-primary");
		mainInfoPanel.addHeaderComponents(StatusSigned);

		StatusFulfilled = new Button(StringConstants.Contract_Deliver);
		StatusFulfilled.setStyleName("erp-btn erp-primary");
		mainInfoPanel.addHeaderComponents(StatusFulfilled);

		StatusClosed = new Button(StringConstants.Contract_Close);
		StatusClosed.setStyleName("erp-btn erp-primary");
		mainInfoPanel.addHeaderComponents(StatusClosed);

		Edit.addClickListener(e -> {
			buildEditMainInfo();
		});

		// Amend操作处理为标准的修改按钮
		amend.addClickListener(e -> {
			// 把当前合同的状态修改 Amend 状态
			ContactAmendMessagBox();
		});

		amendCancel.addClickListener(e -> {
			ContactAmendCancelMessagBox();
		});
		
		cancelPost.addClickListener(e->{
			ContactPostCancelMessagBox();
		});

		// amendPost操作处理 启动审批流程

		amendPost.addClickListener(e -> {

			if (contract.getStatusId().getId() == ItemConstants.CONTRACT_STATUS_ContractAmend) {
				ProcessDefinition processDefintition = repositoryService.createProcessDefinitionQuery()
						.processDefinitionKey("ContractAmend").latestVersion().singleResult();

				Map<String, String> variables = new HashMap<String, String>();
				variables.put("costCenter", contract.getCostCenter().getCostCenterCode());
				variables.put("eventType", "Contract");
				variables.put("eventAction", "Submit");
				variables.put("eventUser", getCurrentUser().getUserid());
				variables.put("eventId", new Integer(contract.getId()).toString());

				formService.submitStartFormData(processDefintition.getId(), variables);
			}

			if (contract.getStatusId().getId() == ItemConstants.CONTRACT_STATUS_ContractAmendReject) {
				List<Task> taskList = taskService.createTaskQuery().processVariableValueEquals("eventType", "Contract")
						.processVariableValueEquals("eventId", new Integer(contract.getId()).toString()).list();
				for (Task task : taskList) {
					Map<String, String> processInsteanceVariables = new HashMap<>();
					processInsteanceVariables.put("RejectedAction", "ReSubmit");
					taskService.setVariables(task.getId(), processInsteanceVariables);
					taskService.setAssignee(task.getId(), getCurrentUser().getUserid());
					taskService.complete(task.getId());
				}
			}

			UI.getCurrent().getNavigator().navigateTo(ContractView.CONTRACT_VIEW);
			ContractView view = (ContractView) UI.getCurrent().getNavigator().getCurrentView();
			ContractStatus cs = new ContractStatus();
			cs.setStatusName("Contract Amend Posted");
			view.updateData(cs);
		});

		StatusSigned.addClickListener(e -> {
			// 判断是否有上传sign状态下的合同文件
			int count = 0;
			for (ContractEventFile contractEventFile : contractEventFileList) {
				if (contractEventFile.getAttachmentType() != null && contractEventFile.getAttachmentType()
						.getId() == ItemConstants.ITWM_ATTACHMENT_Signed_Contract) {
					count = count + 1;
				}
			}
			if (count < 1) {
				NotificationUtil.error("Upload attachments must have a Signed Contract type.");
				return;
			}

			/*
			 * // 最近上传附件时间 Date lastDate =
			 * contractEventFileService.findLastUploadTimeByContract(contract);
			 * 
			 * if (lastDate != null) { if
			 * (lastDate.compareTo(contract.getUpdateTime()) < 0) {
			 * System.out.println("File Date" + lastDate);
			 * System.out.println("Contract Date" + contract.getUpdateTime());
			 * NotificationUtil.error("Please upload a new file."); return; }
			 * else { ContractStatus status = contractStatusService
			 * .findById(ItemConstants.CONTRACT_STATUS_ContractSigned);
			 * contract.setStatusId(status); contractService.save(contract);
			 * 
			 * UI.getCurrent().getNavigator().navigateTo(ContractView.
			 * CONTRACT_VIEW); ContractView view = (ContractView)
			 * UI.getCurrent().getNavigator().getCurrentView();
			 * view.updateData(status); } } else {
			 * NotificationUtil.error("Please upload the file."); return; }
			 */
			ContractStatus status = contractStatusService.findById(ItemConstants.CONTRACT_STATUS_ContractSigned);
			contract.setStatusId(status);
			contractService.save(contract);

			UI.getCurrent().getNavigator().navigateTo(ContractView.CONTRACT_VIEW);
			ContractView view = (ContractView) UI.getCurrent().getNavigator().getCurrentView();
			view.updateData(status);

		});

		StatusFulfilled.addClickListener(e -> {
			ContractStatus cs = contractStatusService.findById(ItemConstants.CONTRACT_STATUS_ContractFulfill);
			contract.setStatusId(cs);
			contractService.save(contract);

			UI.getCurrent().getNavigator().navigateTo(ContractView.CONTRACT_VIEW);
			ContractView view = (ContractView) UI.getCurrent().getNavigator().getCurrentView();
			view.updateData(cs);
		});

		StatusClosed.addClickListener(e -> {
			String invoiceMsg = "";
			String paymentMsg = "";

			List<ContractInvoice> invoiceList = contractInvoiceService.findByContract(contract);
			if (!ObjectUtils.isEmpty(invoiceList)) {
				// StringBuffer sb = new StringBuffer();

				for (ContractInvoice contractInvoice : invoiceList) {

					if (contractInvoice.getInvoiceStatusId() != null && (contractInvoice.getInvoiceStatusId()
							.getId() == ItemConstants.ITEM_INVOICE_CANCEL
							|| contractInvoice.getInvoiceStatusId().getId() == ItemConstants.ITEM_INVOICE_COMPLETED)) {
						continue;
					} else {
						// sb.append(sb.toString().equals("") ? "" : ",")
						// .append(contractInvoice.getInvoiceRef());

						invoiceMsg = "Some of invoices related to the Contract have not been canceled or have not been completed and can not be closed.";
						break;
					}
				}

				// if (!sb.toString().equals("")) {
				// invoiceMsg = "The Invoice("+ sb.toString() +") associated
				// with The Contract have not been canceled or have not been
				// completed and can not be closed.";
				// }
			}

			List<ContractPayment> paymentList = contractPaymentService.findByContract(contract);
			if (!ObjectUtils.isEmpty(paymentList)) {
				// StringBuffer sb = new StringBuffer();

				for (ContractPayment contractPayment : paymentList) {

					if (contractPayment.getPaymentStatus() != null && (contractPayment.getPaymentStatus()
							.getId() == ItemConstants.ITEM_PAYMENT_CANCEL
							|| contractPayment.getPaymentStatus().getId() == ItemConstants.ITEM_PAYMENT_COMPLETED)) {
						continue;
					} else {
						// sb.append(sb.toString().equals("") ? "" : ",")
						// .append(contractPayment.getPaymentRef());

						paymentMsg = "Some of payments related to the Contract have not been canceled or have not been completed and can not be closed.";

						break;
					}
				}

				// if (!sb.toString().equals("")) {
				// paymentMsg = "The Payment("+ sb.toString() +") associated
				// with The Contract have not been canceled or have not been
				// completed and can not be closed.";
				// }
			}

			if (!invoiceMsg.equals("") || !paymentMsg.equals("")) {
				if (!invoiceMsg.equals("") && !paymentMsg.equals("")) {
					NotificationUtil.error(
							"Some of payments and invoices related to the Contract have not been canceled or have not been completed and can not be closed.");
				} else {
					if (!invoiceMsg.equals("")) {
						NotificationUtil.error(invoiceMsg);
					}

					if (!paymentMsg.equals("")) {
						NotificationUtil.error(paymentMsg);
					}
				}

				return;
			}

			ContractStatus cs = contractStatusService.findById(ItemConstants.CONTRACT_STATUS_ContractClose);
			contract.setStatusId(cs);
			contractService.save(contract);

			UI.getCurrent().getNavigator().navigateTo(ContractView.CONTRACT_VIEW);
			ContractView view = (ContractView) UI.getCurrent().getNavigator().getCurrentView();
			view.updateData(cs);
		});

		ConCancel.addClickListener(e -> {
			ContactCancelMessagBox();
		});

		ConSubmit.addClickListener(e -> {

			if (commodityLayout == null || commodityLayout.getComponentCount() == 0) {
				NotificationUtil.error("The Contract has no resources.");
				return;
			}

			if (!checkPrice())
				return;

			if (contractType.getValue() == null) {
				NotificationUtil.error("Contract Type can not be null.");
				return;
			}

			if (paymentTerm.getValue() == null) {
				NotificationUtil.error("Payment Terms can not be null.");
				return;
			}

			// 判断资源是否有必填项未填
			if (!checkResource(contract)) {
				return;
			}
			/*
			 * ZCX 提交前判断附件 1.如果当前合同的状态为草稿状态那么上传附件后才能提交， 2.上传的附件最少要有一个的类型为
			 * Contract Draft类型
			 */
			int count = 0;
			if (contract.getStatusId().getId() == ItemConstants.CONTRACT_STATUS_ContractDraft) {
				if (contractEventFileList.size() < 1) {
					// 提示
					NotificationUtil.error("Please upload attachment.");
					return;
				}
				for (ContractEventFile contractEventFile : contractEventFileList) {
					if (contractEventFile.getAttachmentType() != null && contractEventFile.getAttachmentType()
							.getId() == ItemConstants.ITWM_ATTACHMENT_Contract_Draft) {
						count = count + 1;
					}
				}
				if (count < 1) {
					NotificationUtil.error("Upload attachments must have a Contract Draft type.");
					return;
				}

			}
			/*
			 * ZCX 出口合同提交审批的时候，需要去查找进口合同CounterParty的报船的Event，如果有的话，
			 * 复制内容创建一个出口合同的报船Event
			 */
			if (contract.getRoleId().getId() == ItemConstants.ITEM_ROLE_SELLER) { // 出口
				// 报船
				Item item = itemService.findById(ItemConstants.ITEM_VESSEL_NOMINATION);
				List<Contractresource> contractResourcelist = contractresourceService.findByContract(contract);
				for (Contractresource contractResource : contractResourcelist) {
					// 查询已经存在相同对手 且意向相反的合同
					if (contractResource.getCounterpartyResource() == null) {
						continue;
					}

					List<ContractShipmentEvent> contractShipmentEvents = contractShipmentEventService
							.findByContractresourceAndEventId(contractResource.getCounterpartyResource(), item);
					if (contractShipmentEvents.size() == 0) {
						continue;
					}
					// 查出对手方的Event
					ContractShipmentEvent counterpartyEvent = contractShipmentEvents.get(0);
					if (counterpartyEvent == null) {
						continue;
					}

					// 当前合同资源的Event
					ContractShipmentEvent event = new ContractShipmentEvent();
					List<ContractShipmentEvent> events = contractShipmentEventService
							.findByContractresourceAndEventId(contractResource, item);
					if (events.size() != 0) {
						event = events.get(0);
					}
					event.setContract(contract);
					event.setContractresource(contractResource);
					event.setEventId(counterpartyEvent.getEventId());
					event.setEventName(counterpartyEvent.getEventName());
					event.setEventTime(new Date());
					event.setUpdatedTime(new Timestamp(new Date().getTime()));
					event.setUpdatedBy(getCurrentUser());
					event.setVessel(counterpartyEvent.getVessel());
					event.setDemurrageRate(counterpartyEvent.getDemurrageRate());
					event.setInsuredAmount(counterpartyEvent.getInsuredAmount());
					event.setInsuranceCover(counterpartyEvent.getInsuranceCover());
					event.setUponObl(counterpartyEvent.getUponObl());

					contractShipmentEventService.save(event);

				}
			}

			if (contract.getStatusId().getId() == ItemConstants.CONTRACT_STATUS_ContractDraft) {
				ProcessDefinition processDefintition = repositoryService.createProcessDefinitionQuery()
						.processDefinitionKey("ContractConfirm").latestVersion().singleResult();

				Map<String, String> variables = new HashMap<String, String>();
				variables.put("costCenter", contract.getCostCenter().getCostCenterCode());
				variables.put("eventType", "Contract");
				variables.put("eventAction", "Submit");
				variables.put("eventUser", getCurrentUser().getUserid());
				variables.put("eventId", new Integer(contract.getId()).toString());

				formService.submitStartFormData(processDefintition.getId(), variables);

				UI.getCurrent().getNavigator().navigateTo(ContractView.CONTRACT_VIEW);
				ContractView view = (ContractView) UI.getCurrent().getNavigator().getCurrentView();
				ContractStatus cs = new ContractStatus();
				cs.setStatusName("Contract Posted");
				view.updateData(cs);
			}

			if (contract.getStatusId().getId() == ItemConstants.CONTRACT_STATUS_ContractRejected) {
				List<Task> taskList = taskService.createTaskQuery().processVariableValueEquals("eventType", "Contract")
						.processDefinitionKey("ContractConfirm")
						.processVariableValueEquals("eventId", new Integer(contract.getId()).toString()).list();
				for (Task task : taskList) {
					Map<String, String> processInsteanceVariables = new HashMap<>();
					processInsteanceVariables.put("RejectedAction", "ReSubmit");
					taskService.setVariables(task.getId(), processInsteanceVariables);
					taskService.setAssignee(task.getId(), getCurrentUser().getUserid());
					taskService.complete(task.getId());
				}

				UI.getCurrent().getNavigator().navigateTo(ContractView.CONTRACT_VIEW);
				ContractView view = (ContractView) UI.getCurrent().getNavigator().getCurrentView();
				ContractStatus cs = new ContractStatus();
				cs.setStatusName("Contract Posted");
				view.updateData(cs);
			}

		});

		// 添加商品
		commAdd = new Button(StringConstants.ADD_COMMODITY);
		commAdd.addStyleName("erp-btn erp-primary");
		commAdd.addClickListener(e -> {
			addShipPartyWindow = new AddCommodityWindow(context);
			Contractresource resourceItem = new Contractresource();
			addShipPartyWindow.setWidth("1000");
			resourceItem.setContract(contract);
			resourceItem.setQuantity((double) 0);
			resourceItem.setTolerancePlus(10.0);
			resourceItem.setToleranceMinus(10.0);
			addShipPartyWindow.initNewData(resourceItem);
			UI.getCurrent().addWindow(addShipPartyWindow);
		});
		mainInfoPanel.addBottomComponents(commAdd, "left");

		// mainLayout.addComponent(commAdd);
		// mainInfoPanel.addBottomComponents(commAdd, "left");

		mainLayout.addComponent(footLayout);
		mainLayout.setSizeFull();
		panel.setSizeFull();
		panel.setContent(mainLayout);

		setCompositionRoot(panel);
	}

	/*
	 * ZCX 删除按钮的提示框
	 */
	public MessageBox buildDeleteFileMessageBox(ContractEventFile contractEventFile) {
		MessageBox box = new MessageBox();
		box.setBtnDeleteIcon();
		box.setInfo("Are you sure you want to delete ？");
		box.setYesBtnEvent(e -> {
			box.close();
			deleteFile(contractEventFile);
		});
		box.setNoBtnEvent(e -> {
			box.close();
		});
		return box;

	}

	private void deleteFile(ContractEventFile contractEventFile) {
		if (contractEventFile.getId() == null) {
			// Delete this file from FTP
			ftpSource.deleteFileFtp(contractEventFile.getFileLocation());
		} else {
			// Delete this file from FTP
			ftpSource.deleteFileFtp(contractEventFile.getFileLocation());
			// Delete this file from DB
			contractEventFileService.delete(contractEventFile);
		}
		contractEventFileList.remove(contractEventFile);
		contractEventFileContainer.removeAllItems();
		contractEventFileContainer.addAll(contractEventFileList);
		table.setPageLength(table.getItemIds().size());

	}
	
	public void ContactAmendMessagBox() {
		// 消息提示框
		MessageBox box = new MessageBox();
		box.setBtnConfirmIcon();
		box.setInfo("Do You Want to Amend this Contract?");
		box.setYesBtnEvent(e -> {
			// 保存的提示确认框
			box.close();
			ContractStatus status = contractStatusService.findById(ItemConstants.CONTRACT_STATUS_ContractAmend);
			ContractAmend contractAmend = new ContractAmend();
			BeanUtils.copyProperties(contract, contractAmend);
			contractAmendService.save(contractAmend);
			contract.setStatusId(status);
			contractService.save(contract);
			buildEditMainInfo();

		});
		box.setNoBtnEvent(e -> {
			box.close();
		});
		UI.getCurrent().addWindow(box);
	}

	public void ContactCancelMessagBox() {
		// 消息提示框
		MessageBox box = new MessageBox();
		box.setBtnConfirmIcon();
		box.setInfo("Do You Want to Cancel this Contract?");
		box.setYesBtnEvent(e -> {
			// 保存的提示确认框
			box.close();

			List<Task> taskList = taskService.createTaskQuery().processVariableValueEquals("eventType", "Contract")
					.processDefinitionKey("ContractConfirm")
					.processVariableValueEquals("eventId", new Integer(contract.getId()).toString()).list();
			for (Task task : taskList) {
				Map<String, String> processInsteanceVariables = new HashMap<>();
				processInsteanceVariables.put("RejectedAction", "Delete");
				taskService.setVariables(task.getId(), processInsteanceVariables);
				taskService.setAssignee(task.getId(), getCurrentUser().getUserid());
				taskService.complete(task.getId());
			}

			ProcessDefinition processDefintition = repositoryService.createProcessDefinitionQuery()
					.processDefinitionKey("ContractConfirm").latestVersion().singleResult();
			if (taskList.size() == 0) {
				Map<String, String> variables = new HashMap<String, String>();
				variables.put("costCenter", contract.getCostCenter().getCostCenterCode());
				variables.put("eventType", "Contract");
				variables.put("eventAction", "Delete");
				variables.put("eventUser", getCurrentUser().getUserid());
				variables.put("eventId", new Integer(contract.getId()).toString());

				ProcessInstance processInstance = formService.submitStartFormData(processDefintition.getId(),
						variables);
			}

			UI.getCurrent().getNavigator().navigateTo(ContractView.CONTRACT_VIEW);
			ContractView view = (ContractView) UI.getCurrent().getNavigator().getCurrentView();
			ContractStatus cs = new ContractStatus();
			cs.setId(8);
			cs.setStatusName("Contract Cancel");
			view.updateData(cs);

		});
		box.setNoBtnEvent(e -> {
			box.close();
		});
		UI.getCurrent().addWindow(box);
	}
	
	public void ContactPostCancelMessagBox() {
		// 消息提示框
		MessageBox box = new MessageBox();
		box.setBtnConfirmIcon();
		box.setInfo("Do You Want to Cancel the Apporval Loop of this Contract?");
		box.setYesBtnEvent(e -> {
			// 保存的提示确认框
			box.close();

			List<Task> taskList = taskService.createTaskQuery().processVariableValueEquals("eventType", "Contract")
					.processVariableValueEquals("eventId", new Integer(contract.getId()).toString()).list();
			boolean cancelPostFlag = true;
			for (Task task : taskList) {
				if(task.getName().equalsIgnoreCase("Team Leader Approve")){
					runtimeService.messageEventReceived("cancelMessage", task.getExecutionId());
				}else{
					cancelPostFlag = false;
				}
			}
			if(cancelPostFlag){
				ContractStatus cs = new ContractStatus();
				cs.setId(ItemConstants.CONTRACT_STATUS_ContractDraft);
				contract.setStatusId(cs);
				contractService.save(contract);
				
				UI.getCurrent().getNavigator().navigateTo(ContractView.CONTRACT_VIEW);
				ContractView view = (ContractView) UI.getCurrent().getNavigator().getCurrentView();
				cs.setStatusName("Contract Draft");
				view.updateData(cs);
			}else{
				NotificationUtil.error("Team Leader has approval this contract. Can't cancel the approval loop.");
			}

		});
		box.setNoBtnEvent(e -> {
			box.close();
		});
		UI.getCurrent().addWindow(box);
	}
	

	public void ContactAmendCancelMessagBox() {
		// 消息提示框
		MessageBox box = new MessageBox();
		box.setBtnConfirmIcon();
		box.setInfo("Do You Want to Cancel Amend this Contract?");
		box.setYesBtnEvent(e -> {
			// 保存的提示确认框
			box.close();

			List<Task> taskList = taskService.createTaskQuery().processVariableValueEquals("eventType", "Contract")
					.processVariableValueEquals("eventId", new Integer(contract.getId()).toString()).list();
			for (Task task : taskList) {
				Map<String, String> processInsteanceVariables = new HashMap<>();
				processInsteanceVariables.put("RejectedAction", "Delete");
				taskService.setVariables(task.getId(), processInsteanceVariables);
				taskService.setAssignee(task.getId(), getCurrentUser().getUserid());
				taskService.complete(task.getId());
			}

			ProcessDefinition processDefintition = repositoryService.createProcessDefinitionQuery()
					.processDefinitionKey("ContractAmend").latestVersion().singleResult();
			if (taskList.size() == 0) {
				Map<String, String> variables = new HashMap<String, String>();
				variables.put("costCenter", contract.getCostCenter().getCostCenterCode());
				variables.put("eventType", "Contract");
				variables.put("eventAction", "Delete");
				variables.put("eventUser", getCurrentUser().getUserid());
				variables.put("eventId", new Integer(contract.getId()).toString());

				ProcessInstance processInstance = formService.submitStartFormData(processDefintition.getId(),
						variables);
			}

			UI.getCurrent().getNavigator().navigateTo(ContractView.CONTRACT_VIEW);
			ContractView view = (ContractView) UI.getCurrent().getNavigator().getCurrentView();
			ContractStatus cs = new ContractStatus();
			cs.setId(8);
			cs.setStatusName("Contract Cancel");
			view.updateData(cs);

		});
		box.setNoBtnEvent(e -> {
			box.close();
		});
		UI.getCurrent().addWindow(box);
	}

	// 编辑合同主信息
	private void buildEditMainInfo() {

		// amend状态下 修改的是 amenContract
		// 用于临时存储
		Contract tmpContract = new Contract();
		BeanUtils.copyProperties(this.contract, tmpContract);

		if (this.contract.getStatusId().getId() == ItemConstants.CONTRACT_STATUS_ContractAmend
				|| this.contract.getStatusId().getId() == ItemConstants.CONTRACT_STATUS_ContractAmendReject) {
			amendContract = contractAmendService.findOne(this.contract.getId());
			if (amendContract != null) {
				BeanUtils.copyProperties(amendContract, contract);
				contract.setStatusId(tmpContract.getStatusId());
			}
		}

		mainInfoLayout.removeAllComponents();

		// 自定义容器
		mainInfoPanel = new ERPPanel();
		mainInfoPanel.setHeader(StringConstants.Main_Detail);
		mainInfoLayout.addComponent(mainInfoPanel);

		// gridview
		GridLayout mainInfo = new GridLayout(6, 10);
		mainInfo.addStyleName("erp-form");
		mainInfo.setWidth("100%");
		mainInfo.setSpacing(true);
		mainInfoPanel.addBodyContent(mainInfo);
		// mainInfo.setCaption("Main Detail");

		// ****************************** Line 1 *****************************
		// Contract Reference
		Label ContractReference = new Label(StringConstants.CONTRACT_REFERENCEE + ":");
		ContractReference.addStyleName("erp-form-label");
		refName = new Label(contract.getContractId());
		refName.addStyleName("erp-form-label");

		// Role
		Label Role = new Label(StringConstants.CONTRACT_BUY_SELL + ":");
		Role.addStyleName("erp-form-label");

		roleValue = new OptionGroup();
		roleValue.addStyleName("erp-radio");
		roleValue.setRequired(true);
		roleValue.setRequiredError("Buy/Sell can not be null.");
		ItemGroup roleValueGroup = new ItemGroup();
		roleValueGroup.setId(ItemConstants.GROUP_CONTRACT_ROLE);
		List<Item> roleValueList = itemService.findByItemGroup(roleValueGroup);
		BeanItemContainer<Item> roleValueContainer = new BeanItemContainer<Item>(Item.class);
		roleValueContainer.addAll(roleValueList);
		roleValue.setContainerDataSource(roleValueContainer);
		roleValue.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		roleValue.setItemCaptionPropertyId("name");
		roleValue.setValue(contract.getRoleId());
		roleValue.setEnabled(false);
		roleValue.addStyleName("horizontal");

		// Status
		Label statusLabel = new Label(StringConstants.CONTRACT_STATUS + ":");
		statusLabel.addStyleName("erp-form-label");

		statusValue = new Label();
		statusValue.setEnabled(false);
		statusValue.addStyleName("erp-form-label");

		// ****************************** Line 2 *****************************
		// Offer Counterparty
		Label offerCounterparty = new Label(StringConstants.CONTRACT_OFFER_COUNTERPARTY + ":");
		offerCounterparty.addStyleName("erp-form-label");

		offerCounterpartyValue = new ComboBox();
		offerCounterpartyValue.addStyleName("erp-form-control");
		List<Company> offerCounterpartyValueList = companyService.findActiveByCompanyTypeId(10);
		BeanItemContainer<Company> offerCounterpartyValueContainer = new BeanItemContainer<Company>(Company.class);
		offerCounterpartyValueContainer.addAll(offerCounterpartyValueList);
		offerCounterpartyValue.setContainerDataSource(offerCounterpartyValueContainer);
		offerCounterpartyValue.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		offerCounterpartyValue.setItemCaptionPropertyId("companyCode");
		offerCounterpartyValue.setValue(contract.getOfferCounterparty());

		// Contract Counterparty:
		Label Counterparty = new Label(StringConstants.CONTRACT_COUNTERPARTY + ":");
		Counterparty.addStyleName("erp-form-label");
		CounterpartyValue = new ComboBox();
		CounterpartyValue.addStyleName("erp-form-control");
		CounterpartyValue.setRequired(true);
		CounterpartyValue.setRequiredError("Contract Counterparty can not be null.");
		List<Company> CounterpartyValueList = companyService.findActiveByCompanyTypeId(10);
		BeanItemContainer<Company> CounterpartyValueContainer = new BeanItemContainer<Company>(Company.class);
		CounterpartyValueContainer.addAll(CounterpartyValueList);
		CounterpartyValue.setContainerDataSource(CounterpartyValueContainer);
		CounterpartyValue.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		CounterpartyValue.setItemCaptionPropertyId("companyCode");
		if (contract.getCounterpartyId() != null)
			CounterpartyValue.setValue(contract.getCounterpartyId());
		else
			CounterpartyValue.setValue(contract.getOfferCounterparty());

		// LC issuer
		Label Scounterparty;
		if (contract.getRoleId().getId() == ItemConstants.ITEM_ROLE_SELLER) {
			Scounterparty = new Label(StringConstants.LC_ISSUER + ":");
		} else {
			Scounterparty = new Label(StringConstants.LC_BENEFICIARY + ":");
		}

		Scounterparty.addStyleName("erp-form-label");
		SCounterpartyValue = new ComboBox();
		SCounterpartyValue.addStyleName("erp-form-control");
		List<Company> SCounterpartyValueList = companyService.findActiveByCompanyTypeId(10);
		BeanItemContainer<Company> SCounterpartyValueContainer = new BeanItemContainer<Company>(Company.class);
		SCounterpartyValueContainer.addAll(SCounterpartyValueList);
		SCounterpartyValue.setContainerDataSource(SCounterpartyValueContainer);
		SCounterpartyValue.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		SCounterpartyValue.setItemCaptionPropertyId("companyCode");
		SCounterpartyValue.setValue(contract.getShipCounterpartyId());

		// ****************************** Line 3 *****************************
		// Settlement Counterparty
		Label Icounterparty = new Label(StringConstants.SETTLEMENT_COUNTERPARTY + ":");
		Icounterparty.addStyleName("erp-form-label");
		ICounterpartyValue = new ComboBox();
		ICounterpartyValue.addStyleName("erp-form-control");
		List<Company> ICounterpartyValueList = companyService.findActiveByCompanyTypeId(10);
		BeanItemContainer<Company> ICounterpartyValueContainer = new BeanItemContainer<Company>(Company.class);
		ICounterpartyValueContainer.addAll(ICounterpartyValueList);
		ICounterpartyValue.setContainerDataSource(ICounterpartyValueContainer);
		ICounterpartyValue.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		ICounterpartyValue.setItemCaptionPropertyId("companyCode");
		ICounterpartyValue.setValue(contract.getInvoiceCounterpartyId());

		// Regard as Counterparty
		Label regardCounterparty = new Label(StringConstants.REGARD_AS_COUNTERPARY + ":");
		Counterparty.addStyleName("erp-form-label");
		regardCounterpartyValue = new ComboBox();
		regardCounterpartyValue.addStyleName("erp-form-control");
		List<Company> regardCounterpartyValueList = companyService.findActiveByCompanyTypeId(334);
		BeanItemContainer<Company> regardCounterpartyValueContainer = new BeanItemContainer<Company>(Company.class);
		regardCounterpartyValueContainer.addAll(regardCounterpartyValueList);
		regardCounterpartyValue.setContainerDataSource(regardCounterpartyValueContainer);
		// 设置模式
		regardCounterpartyValue.setItemCaptionMode(ItemCaptionMode.EXPLICIT);
		// 设置标题
		List<Company> companys = regardCounterpartyValueContainer.getItemIds();
		for (Company company : companys) {
			String caption = StringUtils.isTrimEmpty(company.getCompanyNameCn()) ? company.getCompanyName()
					: company.getCompanyNameCn();
			regardCounterpartyValue.setItemCaption(company, caption);
		}

		regardCounterpartyValue.select(contract.getRegardCounterpartyId());

		// Broker
		Label Broker = new Label(StringConstants.BROKER + ":");
		Broker.addStyleName("erp-form-label");
		BrokerValue = new ComboBox();
		BrokerValue.addStyleName("erp-form-control");
		List<Company> BrokerValueList = companyService.findActiveByCompanyTypeId(19);
		BeanItemContainer<Company> BrokerValueContainer = new BeanItemContainer<Company>(Company.class);
		BrokerValueContainer.addAll(BrokerValueList);
		BrokerValue.setContainerDataSource(BrokerValueContainer);
		BrokerValue.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		BrokerValue.setItemCaptionPropertyId("companyCode");
		BrokerValue.setValue(contract.getBroker());

		// ****************************** Line 4 *****************************
		// Contract Date
		Label ContractDate = new Label(StringConstants.CONTRACT_DATE + ":");
		ContractDate.addStyleName("erp-form-label");
		contractDateValue = new DateField();
		contractDateValue.addStyleName("erp-form-control");
		contractDateValue.setDateFormat("yyyy-MM-dd");
		if (contract.getContractDate() == null) {
			contractDateValue.setValue(new Date());
		} else {
			contractDateValue.setValue(contract.getContractDate());
		}

		Label offerConfirmationDate = new Label(StringConstants.OFFER_CONFIRMATION_DATE + ":");
		offerConfirmationDate.addStyleName("erp-form-label");
		offerConfirmationDateValue = new DateField();
		offerConfirmationDateValue.addStyleName("erp-form-control");
		offerConfirmationDateValue.setDateFormat("yyyy-MM-dd");
		offerConfirmationDateValue.setValue(contract.getOfferConfirmationDate());

		// 录入日期，BE-482
		Label createDateLabel = new Label(StringConstants.CREATE_DATE + ":");
		createDateLabel.addStyleName("erp-form-label");
		createDateValue = new DateField();
		createDateValue.addStyleName("erp-form-control");
		createDateValue.setDateFormat("yyyy-MM-dd");
		createDateValue.setValue(contract.getCreateTime());

		// ****************************** Line 5 *****************************
		// Contract Type
		Label ContractType = new Label(StringConstants.CONTRACT_TYPE);
		ContractType.addStyleName("erp-form-label");
		contractTypeValue = new ComboBox();
		contractTypeValue.addStyleName("erp-form-control");
		contractTypeValue.setRequired(true);
		contractTypeValue.setRequiredError("Contract Type can not be null.");
		ItemGroup contractTypeGroup = new ItemGroup();
		contractTypeGroup.setId(ItemConstants.GROUP_CONTRACT_TYPE);
		List<Item> contractTypeList = itemService.findByItemGroup(contractTypeGroup);
		BeanItemContainer<Item> contractTypeValueContainer = new BeanItemContainer<Item>(Item.class);
		contractTypeValueContainer.addAll(contractTypeList);
		contractTypeValue.setContainerDataSource(contractTypeValueContainer);
		contractTypeValue.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		contractTypeValue.setItemCaptionPropertyId("name");
		contractTypeValue.setValue(contract.getContractTypeId());

		contractTypeValue.addValueChangeListener(e -> {
			boolean visible = false;
			if (contractTypeValue.getValue() != null) {
				Item type = (Item) contractTypeValue.getValue();

				if (type.getName().startsWith("LTC")) {
					visible = true;
				}
			}

			LongTermAmount.setVisible(visible);
			longTermAmountTxt.setVisible(visible);
			longTermAmountTxt.setRequired(visible);
		});

		String typeValue = contract.getContractTypeId() == null ? "" : contract.getContractTypeId().getName();

		// Contract Type
		LongTermAmount = new Label("Long Term Amount:");
		LongTermAmount.addStyleName("erp-form-label");
		LongTermAmount.setVisible(typeValue.startsWith("LTC"));
		longTermAmountTxt = new TextField();
		longTermAmountTxt.addStyleName("erp-form-control");
		longTermAmountTxt.setVisible(typeValue.startsWith("LTC"));
		longTermAmountTxt.setRequired(typeValue.startsWith("LTC"));
		longTermAmountTxt.setRequiredError("Long Term Amount can not be null.");
		longTermAmountTxt.addValidator(new RegexpValidator("^\\d{1,10}(.\\d{0,3})?$",
				"The Long Term Amount is a Double and has 1-3 decimal places."));
		longTermAmountTxt.setValue(NumberUtils.doubleToString(contract.getLongTermAmount()));

		longTermAmountTxt.addValueChangeListener(e -> {
			try {
				longTermAmountTxt.validate();
			} catch (InvalidValueException invalidValueException) {
				NotificationUtil.show(invalidValueException.getMessage());
				longTermAmountTxt.setValidationVisible(true);
			}
		});

		// Counterparty Ref
		Label CounterpartyRef = new Label(StringConstants.COUNTERPARY_REF + ":");
		CounterpartyRef.addStyleName("erp-form-label");
		CounterpartyRefValue = new TextField();
		CounterpartyRefValue.addStyleName("erp-form-control");
		if (contract.getCounterpartyRef() != null && !contract.getCounterpartyRef().equals(""))
			CounterpartyRefValue.setValue(contract.getCounterpartyRef());
		CounterpartyRefValue
				.addValidator(new StringLengthValidator("The Counterparty Ref must be 0-50 characters.", 0, 50, true));

		// CIQ Due Date
		Label ciqDueDateLabel = new Label(StringConstants.CIQ_DUE_DATE_AFTER_NOR + ":");
		ciqDueDateLabel.addStyleName("erp-form-label");

		HorizontalLayout ciqLayout = new HorizontalLayout();
		ciqDueDateValue = new TextField();
		if (contract.getCiqDueDate() != null && !contract.getCiqDueDate().equals(""))
			ciqDueDateValue.setValue(contract.getCiqDueDate().toString());
		ciqDueDateValue.addStyleName("erp-form-control");
		Label daysLabel = new Label("days");
		daysLabel.addStyleName("erp-form-label");
		ciqLayout.addComponents(ciqDueDateValue, daysLabel);

		// ****************************** Line 6 *****************************
		// Trader
		Label Trader = new Label(StringConstants.TRADER + ":");
		Trader.addStyleName("erp-form-label");
		TraderValue = new ComboBox();
		TraderValue.addStyleName("erp-form-control");
		TraderValue.setRequired(true);
		TraderValue.setRequiredError("Trader can not be null.");
		List<User> TraderValueList = userService.findAll();
		BeanItemContainer<User> TraderValueContainer = new BeanItemContainer<User>(User.class);
		TraderValueContainer.addAll(TraderValueList);
		TraderValue.setContainerDataSource(TraderValueContainer);
		TraderValue.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		TraderValue.setItemCaptionPropertyId("userid");
		TraderValue.setValue(contract.getTraderId());

		// Cost Center
		Label CostCenter = new Label(StringConstants.INT_BU + ":");
		CostCenter.addStyleName("erp-form-label");
		TeamValue = new ComboBox();
		TeamValue.addStyleName("erp-form-control");
		TeamValue.setRequired(true);
		TeamValue.setRequiredError("Int. BU can not be null.");
		List<CompanyTeam> teamList = userMemeberService.findTeamByUserAndDepartmentName(contract.getTraderId(),
				"Business Department");
		TeamContainer = new BeanItemContainer<CompanyTeam>(CompanyTeam.class);
		TeamContainer.addAll(teamList);
		TeamValue.setContainerDataSource(TeamContainer);
		TeamValue.setItemCaptionMode(ItemCaptionMode.EXPLICIT);
		// 设置标题
		for (CompanyTeam team : teamList) {
			String teamNmae = StringUtils.ObjectToString(team.getName());
			String companyCode = "";
			if (team.getDepartment() != null && team.getDepartment().getCompany() != null)
				companyCode = StringUtils.ObjectToString(team.getDepartment().getCompany().getCompanyCode());

			TeamValue.setItemCaption(team, teamNmae + "(" + companyCode + ")");
		}

		TeamValue.setValue(contract.getCostCenter());

		// TraderLayout.addComponents(TraderValue, TeamValue);
		// mainInfo.addComponent(TraderLayout, 1, 3, 3, 3);

		TraderValue.addValueChangeListener(e -> {
			TeamContainer.removeAllItems();

			if (e.getProperty().getValue() == null) {
				// TeamValue.setRequired(false);
			} else {
				User user = (User) e.getProperty().getValue();

				List<CompanyTeam> teams = userMemeberService.findTeamByUserAndDepartmentName(user,
						"Business Department");

				TeamContainer.removeAllItems();
				TeamContainer.addAll(teams);

				// trader所在的组是否为空，为空TeamContainer制空，不为空则判断
				if (teams.size() <= 0) {
					TeamValue.setValue(null);
					TeamContainer.removeAllItems();
				} else {
					int i = 0;
					int j = 0;
					// 遍历trader所在的组，如果Int.
					// BU的当前值包含在组中，则不作修改，否则制空，同时重新添加traderlist到Int.
					// BU的container中
					for (CompanyTeam companyTeam : teams) {
						if (TeamValue.getValue() != null) {
							CompanyTeam ccompanyTeam = (com.bpt.entity.CompanyTeam) TeamValue.getValue();
							if (!companyTeam.getName().equals(ccompanyTeam.getName())) {

								j++;
								continue;
							} else
								i++;
						}
					}
					// j大于零且i等于零，说名当前Int. BU值没有包含在trader所在的组中，需重新添加
					if (j > 0 && i == 0) {
						TeamValue.setValue(null);
						TeamContainer.removeAllItems();
						TeamContainer.addAll(teams);
					}

				}

				// 设置标题
				for (CompanyTeam team : teams) {
					String teamNmae = StringUtils.ObjectToString(team.getName());
					String companyCode = "";
					if (team.getDepartment() != null && team.getDepartment().getCompany() != null)
						companyCode = StringUtils.ObjectToString(team.getDepartment().getCompany().getCompanyCode());

					TeamValue.setItemCaption(team, teamNmae + "(" + companyCode + ")");
				}
			}
		});

		// Operation User
		Label OperationUser = new Label(StringConstants.OPERATION_USERR + ":");
		OperationUser.addStyleName("erp-form-label");
		OperationUserValue = new ComboBox();
		OperationUserValue.setEnabled(false);
		OperationUserValue.addStyleName("erp-form-control");
		OperationUserValue.setRequired(true);
		OperationUserValue.setRequiredError("Operation User can not be null.");
		List<User> OperationUserValueList = userService.findAll();
		BeanItemContainer<User> OperationUserValueContainer = new BeanItemContainer<User>(User.class);
		OperationUserValueContainer.addAll(OperationUserValueList);
		OperationUserValue.setContainerDataSource(OperationUserValueContainer);
		OperationUserValue.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		OperationUserValue.setItemCaptionPropertyId("userid");
		OperationUserValue.setValue(contract.getOperationUserId());

		// ****************************** Line 7 *****************************
		// Payment Terms
		Label PaymentTerms = new Label(StringConstants.PAYMENT_TERMS + ":");
		PaymentTerms.addStyleName("erp-form-label");
		PaymentTermsValue = new ComboBox();
		PaymentTermsValue.setRequired(true);
		PaymentTermsValue.setRequiredError("Payment Terms can not be null.");
		PaymentTermsValue.addStyleName("erp-form-control");
		ItemGroup PaymentTermsValueGroup = new ItemGroup();
		PaymentTermsValueGroup.setId(ItemConstants.GROUP_PAYMENT_TERM);
		List<Item> PaymentTermsValueList = itemService.findByItemGroup(PaymentTermsValueGroup);
		BeanItemContainer<Item> PaymentTermsValueContainer = new BeanItemContainer<Item>(Item.class);
		PaymentTermsValueContainer.addAll(PaymentTermsValueList);
		PaymentTermsValue.setContainerDataSource(PaymentTermsValueContainer);
		PaymentTermsValue.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		PaymentTermsValue.setItemCaptionPropertyId("name");
		PaymentTermsValue.setValue(contract.getPaymentTermId());

		Label paymentDueDate = new Label();

		// zcx最后付款日期

		paymentDueDate.addStyleName("erp-form-label");

		HorizontalLayout paymentDueDateLayout = new HorizontalLayout();
		paymentDueDateLayout.setWidth("250px");
		paymentDueDatePre = new ComboBox();
		paymentDueDatePre.addStyleName("erp-form-control");
		paymentDueDatePre.setNullSelectionItemId("");
		paymentDueDatePre.setWidth("80px");
		// 设置模式
		paymentDueDatePre.setItemCaptionMode(ItemCaptionMode.EXPLICIT);
		// 设置标题
		paymentDueDatePre.addItem("LD");
		paymentDueDatePre.setItemCaption("LD", "after B/L Issue Date");
		paymentDueDatePre.addItem("CD");
		paymentDueDatePre.setItemCaption("CD", "after Contract Date");
		paymentDueDatePre.addItem("DD");
		paymentDueDatePre.setItemCaption("DD", "Determine the date");
		paymentDueDatePre.select("DD");
		// payment terms的值为lc时，不添加'Before Laycan Start' BE-691
		Item its = (Item) PaymentTermsValue.getValue();
		if (its != null) {
			if (its.getName().equals("L/C")) {
				paymentDueDate.setValue(StringConstants.LATEST_LC_ISSUE_DATE + ":");
			} else {
				paymentDueDate.setValue(StringConstants.LATEST_PAYMENT_DUE_DATE + ":");
				paymentDueDatePre.addItem("BD");
				paymentDueDatePre.setItemCaption("BD", "Before Laycan Start");
			}
		} else {
			paymentDueDate.setValue(StringConstants.LATEST_LC_ISSUE_DATE + ":");
		}

		PaymentTermsValue.addValueChangeListener(e -> {
			Item it = (Item) PaymentTermsValue.getValue();
			if (it != null) {
				if (it.getName().equals("L/C")) {
					paymentDueDate.setValue(StringConstants.LATEST_LC_ISSUE_DATE + ":");
					if (!paymentDueDatePre.getItemCaption("BD").equals("")) {
						paymentDueDatePre.removeItem("BD");
					}
				} else {
					paymentDueDate.setValue(StringConstants.LATEST_PAYMENT_DUE_DATE + ":");
					paymentDueDatePre.addItem("BD");
					paymentDueDatePre.setItemCaption("BD", "Before Laycan Start");
				}
			} else {
				paymentDueDate.setValue(StringConstants.LATEST_LC_ISSUE_DATE + ":");
				if (!paymentDueDatePre.getItemCaption("BD").equals("")) {
					paymentDueDatePre.removeItem("BD");
				}
			}
		});

		String name = contract.getPaymentDueDate();
		String lastName = "";
		if (name != null) {
			String preName = name.substring(0, 2);
			if (preName.equals("LD")) {
				paymentDueDatePre.select("LD");
			} else if (preName.equals("CD")) {
				paymentDueDatePre.select("CD");
			} else if (preName.equals("DD")) {
				paymentDueDatePre.select("DD");
			} else if (preName.equals("BD")) {
				paymentDueDatePre.select("BD");
			}
			lastName = name.substring(2, name.length());
		}
		VerticalLayout varyLayout = new VerticalLayout();
		Label dayLabel = new Label("days");
		if (paymentDueDatePre.getValue().equals("DD")) {
			dayLabel.setVisible(false);
		}
		paymentDueDateLayout.addComponents(paymentDueDatePre, varyLayout, dayLabel);

		paymentDueDateTxt = new TextField();
		paymentDueDateTxt.setVisible(false);
		paymentDueDateTxt.setWidth("80px");
		paymentDueDateTxt.setValue(lastName);
		paymentDueDateTxt.setRequired(true);
		paymentDueDateTxt.addValidator(new RegexpValidator("^\\d{1,10}$", "The Days is a positive Integer."));

		varyLayout.addComponent(paymentDueDateTxt);
		varyLayout.setComponentAlignment(paymentDueDateTxt, Alignment.MIDDLE_LEFT);

		// mainInfo.addComponent(dayLabel, 2 , 6);

		varyLayout.addComponent(paymentDueDateTxt);
		varyLayout.setComponentAlignment(paymentDueDateTxt, Alignment.MIDDLE_LEFT);

		paymentDueDateDte = new DateField();
		varyLayout.addComponent(paymentDueDateDte);
		varyLayout.setComponentAlignment(paymentDueDateDte, Alignment.MIDDLE_LEFT);
		paymentDueDateDte.setVisible(true);
		paymentDueDateDte.setRequired(true);
		paymentDueDateDte.setWidth("120px");
		paymentDueDateDte.setDateFormat("yyyy-MM-dd");
		paymentDueDateDte.setRequiredError("Date can not be null.");

		if (contract.getPaymentDueDate() != null) {
			String paymentDueDatevalue = contract.getPaymentDueDate();
			if (!StringUtils.isTrimEmpty(paymentDueDatevalue)) {
				if (paymentDueDatevalue.startsWith("DD")) {
					paymentDueDatePre.select("DD");

					String str = paymentDueDatevalue.substring(2, paymentDueDatevalue.length());
					Date date = null;
					DateFormat df = new SimpleDateFormat("yyyy-MM-dd");
					try {
						if (!StringUtils.isTrimEmpty(str))
							date = df.parse(str);
					} catch (java.text.ParseException e1) {
						e1.printStackTrace();
					}
					dayLabel.setVisible(false);
					paymentDueDateDte.setValue(date);
					paymentDueDateDte.setVisible(true);
					paymentDueDateDte.setRequired(true);

					paymentDueDateTxt.setVisible(false);
					paymentDueDateTxt.setRequired(false);

				} else {
					if (paymentDueDatevalue.startsWith("LD")) {
						paymentDueDatePre.select("LD");
					} else if (paymentDueDatevalue.startsWith("CD")) {
						paymentDueDatePre.select("CD");
					} else if (paymentDueDatevalue.startsWith("BD")) {
						paymentDueDatePre.select("BD");
					}

					paymentDueDateDte.setVisible(false);
					paymentDueDateDte.setRequired(false);
					dayLabel.setVisible(true);
					paymentDueDateTxt.setValue(paymentDueDatevalue.substring(2, paymentDueDatevalue.length()));
					paymentDueDateTxt.setVisible(true);
					paymentDueDateTxt.setRequired(true);
				}
			}
		}

		varyLayout.addComponents(paymentDueDateTxt, paymentDueDateDte);

		paymentDueDatePre.addValueChangeListener(e -> {
			if (paymentDueDatePre.getValue() != null) {
				if (paymentDueDatePre.getValue().equals("DD")) {
					paymentDueDateDte.setVisible(true);
					paymentDueDateDte.setRequired(true);

					dayLabel.setVisible(false);
					paymentDueDateTxt.setVisible(false);
					paymentDueDateTxt.setRequired(false);
				} else if (paymentDueDatePre.getValue().equals("LD") || paymentDueDatePre.getValue().equals("CD")
						|| paymentDueDatePre.getValue().equals("BD")) {
					paymentDueDateDte.setVisible(false);
					paymentDueDateDte.setRequired(false);

					paymentDueDateTxt.setValue("");
					dayLabel.setVisible(true);
					paymentDueDateTxt.setVisible(true);
					paymentDueDateTxt.setRequired(true);
				}
			}

		});

		mainInfo.addComponent(ContractReference, 0, 0);
		mainInfo.addComponent(refName, 1, 0);
		mainInfo.addComponent(Role, 2, 0);
		mainInfo.addComponent(roleValue, 3, 0);
		mainInfo.addComponent(statusLabel, 4, 0);
		mainInfo.addComponent(statusValue, 5, 0);
		mainInfo.addComponent(offerCounterparty, 0, 1);
		mainInfo.addComponent(offerCounterpartyValue, 1, 1);
		mainInfo.addComponent(Counterparty, 0, 3);
		mainInfo.addComponent(CounterpartyValue, 1, 3);
		mainInfo.addComponent(Scounterparty, 0, 5);
		mainInfo.addComponent(SCounterpartyValue, 1, 5);
		mainInfo.addComponent(Icounterparty, 0, 2);
		mainInfo.addComponent(ICounterpartyValue, 1, 2);
		mainInfo.addComponent(regardCounterparty, 0, 4);
		mainInfo.addComponent(regardCounterpartyValue, 1, 4);
		mainInfo.addComponent(Broker, 4, 2);
		mainInfo.addComponent(BrokerValue, 5, 2);
		mainInfo.addComponent(ContractDate, 2, 1);
		mainInfo.addComponent(contractDateValue, 3, 1);
		mainInfo.addComponent(offerConfirmationDate, 2, 3);
		mainInfo.addComponent(offerConfirmationDateValue, 3, 3);
		mainInfo.addComponent(createDateLabel, 4, 3);
		mainInfo.addComponent(createDateValue, 5, 3);
		mainInfo.addComponent(ContractType, 4, 1);
		mainInfo.addComponent(contractTypeValue, 5, 1);
		mainInfo.addComponent(LongTermAmount, 2, 4);
		mainInfo.addComponent(longTermAmountTxt, 3, 4);
		mainInfo.addComponent(CounterpartyRef, 4, 4);
		mainInfo.addComponent(CounterpartyRefValue, 5, 4);
		mainInfo.addComponent(Trader, 2, 2);
		mainInfo.addComponent(TraderValue, 3, 2);
		mainInfo.addComponent(CostCenter, 2, 5);
		mainInfo.addComponent(TeamValue, 3, 5);
		mainInfo.addComponent(OperationUser, 4, 5);
		mainInfo.addComponent(OperationUserValue, 5, 5);
		mainInfo.addComponent(PaymentTerms, 0, 6);
		mainInfo.addComponent(PaymentTermsValue, 1, 6);
		mainInfo.addComponent(paymentDueDate, 2, 6);
		mainInfo.addComponent(paymentDueDateLayout, 3, 6);
		mainInfo.addComponent(ciqDueDateLabel, 4, 6);
		mainInfo.addComponent(ciqLayout, 5, 6);

		// ****************************** Line 8 *****************************
		// Payment Terms Remarks
		Label paymentTermsRemarksLabel = new Label(StringConstants.PAYMENT_TERMS_REMARKS + ":");
		paymentTermsRemarksLabel.addStyleName("erp-form-label");
		mainInfo.addComponent(paymentTermsRemarksLabel, 0, 7);

		paymentTermsRemarksValue = new TextArea();
		paymentTermsRemarksValue.setHeight("60px");
		paymentTermsRemarksValue.setWidth("100%");
		if (contract.getPaymentTermsRemarks() != null && !contract.getPaymentTermsRemarks().equals(""))
			paymentTermsRemarksValue.setValue(contract.getPaymentTermsRemarks());
		// paymentTermsRemarksValue.addStyleName("erp-form-control");
		mainInfo.addComponent(paymentTermsRemarksValue, 1, 7, 5, 7);

		// ****************************** Line 9 *****************************
		// Strategy
		// Label strategyLabel = new Label(StringConstants.STRATEGYY + ":");
		// strategyLabel.addStyleName("erp-form-label");
		// mainInfo.addComponent(strategyLabel, 0, 8);

		// strategyValue = new TextArea();
		// strategyValue.setHeight("60px");
		// strategyValue.setWidth("100%");
		// if (contract.getStrategy() != null &&
		// !contract.getStrategy().equals(""))
		// strategyValue.setValue(contract.getStrategy());
		// // strategyValue.addStyleName("erp-form-control");
		// mainInfo.addComponent(strategyValue, 1, 8, 5, 8);

		// ****************************** Line 10 *****************************
		// Additional Remarks
		Label additionalRemarksLabel = new Label(StringConstants.ADDITIONAL_REMARKS + ":");
		additionalRemarksLabel.addStyleName("erp-form-label");
		mainInfo.addComponent(additionalRemarksLabel, 0, 8);

		additionalRemarksValue = new TextArea();
		additionalRemarksValue.setHeight("60px");
		additionalRemarksValue.setWidth("100%");
		if (contract.getAdditionalRemarks() != null && !contract.getAdditionalRemarks().equals(""))
			additionalRemarksValue.setValue(contract.getAdditionalRemarks());
		// additionalRemarksValue.addStyleName("erp-form-control");
		mainInfo.addComponent(additionalRemarksValue, 1, 8, 5, 8);

		if (contract.getStatusId().getId() == ItemConstants.CONTRACT_STATUS_ContractConfirmed) {
			roleValue.setEnabled(false);
			contractDateValue.setEnabled(true);
			offerCounterpartyValue.setEnabled(false);
			CounterpartyValue.setEnabled(false);
			SCounterpartyValue.setEnabled(false);
			ICounterpartyValue.setEnabled(false);
			regardCounterpartyValue.setEnabled(false);
			BrokerValue.setEnabled(false);
			offerConfirmationDateValue.setEnabled(false);
			createDateValue.setEnabled(false);
			contractTypeValue.setEnabled(false);
			longTermAmountTxt.setEnabled(false);
			CounterpartyRefValue.setEnabled(false);
			ciqDueDateValue.setEnabled(false);
			TraderValue.setEnabled(false);
			TeamValue.setEnabled(false);
			paymentDueDateLayout.setEnabled(false);
			paymentTermsRemarksValue.setEnabled(false);
			PaymentTermsValue.setEnabled(false);
			// strategyValue.setEnabled(false);
			additionalRemarksValue.setEnabled(false);
		} else {
			roleValue.setEnabled(false);
			contractDateValue.setEnabled(true);
			CounterpartyValue.setEnabled(true);
			offerCounterpartyValue.setEnabled(true);
			SCounterpartyValue.setEnabled(true);
			ICounterpartyValue.setEnabled(true);
			regardCounterpartyValue.setEnabled(true);
			BrokerValue.setEnabled(true);
			offerConfirmationDateValue.setEnabled(true);
			createDateValue.setEnabled(false);
			contractTypeValue.setEnabled(true);
			longTermAmountTxt.setEnabled(true);
			CounterpartyRefValue.setEnabled(true);
			ciqDueDateValue.setEnabled(true);
			TraderValue.setEnabled(true);
			TeamValue.setEnabled(true);
			paymentDueDateLayout.setEnabled(true);
			PaymentTermsValue.setEnabled(true);
			// strategyValue.setEnabled(true);
			additionalRemarksValue.setEnabled(true);
			paymentTermsRemarksValue.setEnabled(true);
		}

		// 删除所有自定义容器头部组件
		// operation.removeAllComponents();
		mainInfoPanel.removeAllHeaderComponents();

		// 提交编辑
		Submit = new Button(StringConstants.SAVE);
		Submit.addStyleName("erp-btn erp-dark");

		// 取消编辑
		Cancel = new Button(StringConstants.CANCEL);
		Cancel.addStyleName("erp-btn erp-secondary");

		// operation.addComponent(Submit);
		mainInfoPanel.addHeaderComponents(Submit);
		// operation.addComponent(Cancel);
		mainInfoPanel.addHeaderComponents(Cancel);
		// operation.setComponentAlignment(Submit, Alignment.MIDDLE_LEFT);
		// operation.setComponentAlignment(Cancel, Alignment.MIDDLE_LEFT);
		mainInfoPanel.addBottomComponents(commAdd, "left");
		// 恢复
		// BeanUtils.copyProperties(tmpContract, this.contract);

		initEvent();

	}

	private void initEvent() {
		Submit.addClickListener(e -> {
			if (!check())
				return;
			// 保存主项信息
			UpdateMainInfo();
			mainInfoLayout.removeAllComponents();
			buildMainInfo();
			initDate(contract);
			mainInfoPanel.removeAllHeaderComponents();
			mainInfoPanel.addHeaderComponents(Edit);
			mainInfoPanel.addHeaderComponents(amend);
			mainInfoPanel.addHeaderComponents(amendPost);
			mainInfoPanel.addHeaderComponents(amendCancel);
			mainInfoPanel.addHeaderComponents(ConSubmit);
			mainInfoPanel.addHeaderComponents(ConCancel);
			mainInfoPanel.addHeaderComponents(StatusSigned);
			mainInfoPanel.addHeaderComponents(cancelPost);
			mainInfoPanel.addHeaderComponents(StatusFulfilled);
			mainInfoPanel.addBottomComponents(commAdd, "left");
		});

		Cancel.addClickListener(e -> {
			mainInfoLayout.removeAllComponents();
			buildMainInfo();
			initDate(contract);
			mainInfoPanel.removeAllHeaderComponents();
			mainInfoPanel.addHeaderComponents(Edit);
			mainInfoPanel.addHeaderComponents(amend);
			mainInfoPanel.addHeaderComponents(amendPost);
			mainInfoPanel.addHeaderComponents(amendCancel);
			mainInfoPanel.addHeaderComponents(ConSubmit);
			mainInfoPanel.addHeaderComponents(ConCancel);
			mainInfoPanel.addHeaderComponents(StatusSigned);
			mainInfoPanel.addHeaderComponents(cancelPost);
			mainInfoPanel.addHeaderComponents(StatusFulfilled);
			mainInfoPanel.addBottomComponents(commAdd, "left");
		});

		offerCounterpartyValue.addValueChangeListener(e -> {
			Company company = (Company) offerCounterpartyValue.getValue();
			if (company != null) {
				CounterpartyValue.setValue(company);
			}
		});

		CounterpartyValue.addValueChangeListener(e -> {
			Company company = (Company) CounterpartyValue.getValue();
			if (company != null) {
				SCounterpartyValue.setValue(company);
			}
		});

		SCounterpartyValue.addValueChangeListener(e -> {
			Company company = (Company) SCounterpartyValue.getValue();
			if (company != null) {
				ICounterpartyValue.setValue(company);
			}
		});
	}

	private boolean check() {
		if (roleValue.getValue() == null || roleValue.getValue().equals("")) {
			NotificationUtil.error("Role can not be null");
			return false;
		}
		if (CounterpartyValue.getValue() == null || CounterpartyValue.getValue().equals("")) {
			NotificationUtil.error("Contract Counterparyt can not be null");
			return false;
		}
		if (contractTypeValue.getValue() == null || contractTypeValue.getValue().equals("")) {
			NotificationUtil.error("Contract Type can not be null");
			return false;
		}

		Item type = (Item) contractTypeValue.getValue();
		if (type.getName().startsWith("LTC")) {
			if (longTermAmountTxt.getValue() == null || longTermAmountTxt.getValue().equals("")) {
				NotificationUtil.error("Long Term Amount can not be null");
				return false;
			}

			if (!longTermAmountTxt.getValue().matches("^\\d{1,10}(.\\d{0,3})?")) {
				NotificationUtil.error("The Long Term Amount is a Double and has 1-3 decimal places.");
				return false;
			}
		}

		if (TraderValue.getValue() == null || TraderValue.getValue().equals("")) {
			NotificationUtil.error("Trader can not be null");
			return false;
		}
		if (TeamValue.getValue() == null) {
			NotificationUtil.error("Int. BU can not be null");
			return false;
		}

		if (OperationUserValue.getValue() == null || OperationUserValue.getValue().equals("")) {
			NotificationUtil.error("Operation User can not be null");
			return false;
		}
		if (PaymentTermsValue.getValue() == null || PaymentTermsValue.getValue().equals("")) {
			NotificationUtil.error("PaymentTermsValue can not be null");
			return false;
		}

		return true;
	}

	// 更新主信息
	private void UpdateMainInfo() {

		SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
		contract.setRoleId((Item) roleValue.getValue());
		contract.setContractDate(contractDateValue.getValue());
		contract.setContractTypeId((Item) contractTypeValue.getValue());
		contract.setCounterpartyId((Company) CounterpartyValue.getValue());
		contract.setRegardCounterpartyId((Company) regardCounterpartyValue.getValue());
		contract.setTraderId((User) TraderValue.getValue());
		contract.setOperationUserId((User) OperationUserValue.getValue());
		contract.setPaymentTermId((Item) PaymentTermsValue.getValue());
		contract.setUpdateBy(getCurrentUser());
		contract.setUpdateTime(new Date());

		Item type = (Item) contractTypeValue.getValue();

		if (type.getName().startsWith("LTC")) {
			contract.setLongTermAmount(NumberUtils.parseDouble(longTermAmountTxt.getValue()));
		} else {
			contract.setLongTermAmount(0D);
		}

		contract.setOfferConfirmationDate(offerConfirmationDateValue.getValue());

		if (SCounterpartyValue.getValue() == null)
			contract.setShipCounterpartyId(null);
		else
			contract.setShipCounterpartyId((Company) SCounterpartyValue.getValue());

		if (ICounterpartyValue.getValue() == null)
			contract.setInvoiceCounterpartyId(null);
		else
			contract.setInvoiceCounterpartyId((Company) ICounterpartyValue.getValue());

		if (BrokerValue.getValue() == null)
			contract.setBroker(null);
		else
			contract.setBroker((Company) BrokerValue.getValue());

		if (CounterpartyRefValue.getValue().equals(""))
			contract.setCounterpartyRef(null);
		else
			contract.setCounterpartyRef(CounterpartyRefValue.getValue());

		if (paymentDueDatePre.getValue() == null && paymentDueDatePre.getValue().equals(""))
			contract.setPaymentDueDate(null);
		else {
			if (paymentDueDatePre.getValue().equals("DD")) {
				String d = "";
				if (paymentDueDateDte.getValue() != null)
					d = sdf.format(paymentDueDateDte.getValue());
				contract.setPaymentDueDate(paymentDueDatePre.getValue() + d);
			} else {
				contract.setPaymentDueDate(paymentDueDatePre.getValue() + paymentDueDateTxt.getValue());
			}
		}

		if (PaymentTermsValue.getValue() != null)
			contract.setPaymentTermId((Item) PaymentTermsValue.getValue());

		if (additionalRemarksValue.getValue() == null || additionalRemarksValue.getValue().equals(""))
			contract.setAdditionalRemarks(null);
		else
			contract.setAdditionalRemarks(additionalRemarksValue.getValue());

		if (offerCounterpartyValue.getValue() == null)
			contract.setOfferCounterparty(null);
		else
			contract.setOfferCounterparty((Company) offerCounterpartyValue.getValue());

		/*
		 * if (offerConfirmationDateValue.getValue() == null)
		 * contract.setOfferConfirmationDate(null); else
		 * contract.setOfferConfirmationDate(offerConfirmationDateValue.getValue
		 * ());
		 */

		if (ciqDueDateValue.getValue() != null && !ciqDueDateValue.getValue().equals(""))
			contract.setCiqDueDate(Integer.parseInt(ciqDueDateValue.getValue()));
		else
			contract.setCiqDueDate(null);

		if (paymentTermsRemarksValue.getValue() != null || !paymentTermsRemarksValue.getValue().equals(""))
			contract.setPaymentTermsRemarks(paymentTermsRemarksValue.getValue());
		else
			contract.setPaymentTermsRemarks(null);
		// Strategy
		// if (strategyValue.getValue() == null ||
		// strategyValue.getValue().equals(""))
		// contract.setStrategy(null);
		// else
		// contract.setStrategy(strategyValue.getValue());

		// 2017-02-14 BE-45
		if (TeamValue.getValue() != null) {
			contract.setCostCenter((CompanyTeam) TeamValue.getValue());
		}

		// 如果合同在标注状态 则合同修改时 保存到合同表的amendxml字段中
		if (contract.getStatusId().getId() == ItemConstants.CONTRACT_STATUS_ContractAmend
				|| contract.getStatusId().getId() == ItemConstants.CONTRACT_STATUS_ContractAmendReject) {
			ContractAmend contractAmend = contractAmendService.findOne(this.contract.getId());
			ContractStatus Amendstatus = new ContractStatus();
			if (contractAmend != null) {
				Amendstatus = contractAmend.getStatusId();
			} else {
				Amendstatus.setId(ItemConstants.CONTRACT_STATUS_ContractConfirmed);
			}
			BeanUtils.copyProperties(contract, contractAmend);
			contractAmend.setStatusId(Amendstatus);
			contractAmendService.save(contractAmend);
		} else {
			contractService.save(contract);
		}

	}

	// 主项Label显示的页面
	private void buildMainInfo() {

		mainInfoLayout.removeAllComponents();

		HorizontalLayout mainLayout = new HorizontalLayout();
		mainLayout.setSpacing(true);
		mainLayout.setWidth("100%");
		mainInfoLayout.addComponent(mainLayout);

		// 自定义容器
		mainInfoPanel = new ERPPanel();
		mainInfoPanel.setHeader(StringConstants.Main_Detail);
		mainLayout.addComponent(mainInfoPanel);
		mainLayout.setExpandRatio(mainInfoPanel, 3.0f);

		// gridview
		GridLayout mainInfo = new GridLayout(6, 10);
		mainInfo.setColumnExpandRatio(0, 1f);
		mainInfo.setColumnExpandRatio(1, 1.5f);
		mainInfo.setColumnExpandRatio(2, 1f);
		mainInfo.setColumnExpandRatio(3, 1.5f);
		mainInfo.setColumnExpandRatio(4, 1f);
		mainInfo.setColumnExpandRatio(5, 1.5f);
		mainInfo.addStyleName("erp-form-view");
		mainInfo.setWidth("100%");
		// mainInfo.setSpacing(true);
		mainInfoPanel.addBodyContent(mainInfo);
		// *********************** Line 1 **************************************
		// Contract Reference
		Label ContractReference = new Label(StringConstants.CONTRACT_REFERENCEE + ":");
		ContractReference.addStyleName("erp-control-label");
		refName = new Label();
		refName.addStyleName("erp-form-control");

		// Role
		Label Role = new Label(StringConstants.CONTRACT_BUY_SELL + ":");
		Role.addStyleName("erp-control-label");
		role = new Label();
		role.addStyleName("erp-form-control");

		// Status
		Label Status = new Label(StringConstants.CONTRACT_STATUS + ":");
		Status.addStyleName("erp-control-label");
		status = new Label();
		status.addStyleName("erp-form-control");

		// *********************** Line 2 **************************************

		// Offer Counterparty
		Label OfferCounterparty = new Label(StringConstants.CONTRACT_OFFER_COUNTERPARTY + ":");
		OfferCounterparty.addStyleName("erp-control-label");
		offerCounterparty = new Label();
		offerCounterparty.addStyleName("erp-form-control");

		// Contract Counterparty
		Label Counterparty = new Label(StringConstants.CONTRACT_COUNTERPARTY + ":");
		Counterparty.addStyleName("erp-control-label");
		counterparty = new Label();
		counterparty.addStyleName("erp-form-control");

		// LC issuer
		Scounterparty = new Label();
		Scounterparty.addStyleName("erp-control-label");
		scounterparty = new Label();
		scounterparty.addStyleName("erp-form-control");

		// *********************** Line 3 **************************************
		// Settlement Counterparty
		Label Icounterparty = new Label(StringConstants.SETTLEMENT_COUNTERPARTY + ":");
		Icounterparty.addStyleName("erp-control-label");
		icounterparty = new Label();
		icounterparty.addStyleName("erp-form-control");

		// Regard as Counterparty
		Label RegardCounterparty = new Label(StringConstants.REGARD_AS_COUNTERPARY + ":");
		RegardCounterparty.addStyleName("erp-control-label");
		regardCounterparty = new Label();
		regardCounterparty.addStyleName("erp-form-control");

		// Broker
		Label Broker = new Label(StringConstants.BROKER + ":");
		Broker.addStyleName("erp-control-label");
		broker = new Label();
		broker.addStyleName("erp-form-control");

		// *********************** Line 4 **************************************
		// Contract Date
		Label ContractDate = new Label(StringConstants.CONTRACT_DATE + ":");
		ContractDate.addStyleName("erp-control-label");
		contractDate = new Label();
		contractDate.addStyleName("erp-form-control");

		Label OfferConfirmationDate = new Label(StringConstants.OFFER_CONFIRMATION_DATE + ":");
		// OfferConfirmationDate.setVisible(false);
		OfferConfirmationDate.addStyleName("erp-control-label");

		offerConfirmationDate = new Label();
		// offerConfirmationDate.setVisible(false);
		offerConfirmationDate.addStyleName("erp-form-control");

		// 录入日期，BE-482
		Label createDateLabel = new Label(StringConstants.CREATE_DATE + ":");
		createDateLabel.addStyleName("erp-control-label");
		createDateLabel.setSizeFull();
		createDate = new Label();
		createDate.addStyleName("erp-form-control");

		// *********************** Line 5 **************************************
		// Contract Type
		Label ContractType = new Label(StringConstants.CONTRACT_TYPE + ":");
		ContractType.addStyleName("erp-control-label");
		contractType = new Label();
		contractType.addStyleName("erp-form-control");

		LongTermAmount = new Label("　");
		LongTermAmount.addStyleName("erp-control-label");
		longTermAmount = new Label();
		longTermAmount.addStyleName("erp-form-control");

		// Counterparty Ref
		Label CounterpartyRef = new Label(StringConstants.COUNTERPARY_REF + ":");
		CounterpartyRef.addStyleName("erp-control-label");
		counterpartyRef = new Label();
		counterpartyRef.addStyleName("erp-form-control");

		// CIQ Due Date
		Label CiqDueDateLabel = new Label(StringConstants.CIQ_DUE_DATE_AFTER_NOR + ":");
		CiqDueDateLabel.addStyleName("erp-control-label");

		/* 水平布局 */
		ciqDueDateLabel = new Label();
		ciqDueDateLabel.addStyleName("erp-form-control");

		// *********************** Line 6 **************************************
		// Trader
		Label Trader = new Label(StringConstants.TRADER + ":");
		Trader.addStyleName("erp-control-label");
		trader = new Label();
		trader.addStyleName("erp-form-control");

		// Cost Center
		Label CostCenter = new Label(StringConstants.INT_BU + ":");
		CostCenter.addStyleName("erp-control-label");
		costCenter = new Label();
		costCenter.addStyleName("erp-form-control");

		// Operation User
		Label OperationUser = new Label(StringConstants.OPERATION_USERR + ":");
		OperationUser.addStyleName("erp-control-label");
		operationUser = new Label();
		operationUser.addStyleName("erp-form-control");

		// *********************** Line 7 **************************************
		// Payment Terms
		Label PaymentTerms = new Label(StringConstants.PAYMENT_TERMS + ":");
		PaymentTerms.addStyleName("erp-control-label");
		paymentTerm = new Label();
		paymentTerm.addStyleName("erp-form-control");

		// PaymentDueDate
		PaymentDueDate = new Label();
		PaymentDueDate.addStyleName("erp-control-label");
		paymentDueDate = new Label();
		paymentDueDate.addStyleName("erp-form-control");

		mainInfo.addComponent(ContractReference, 0, 0);
		mainInfo.addComponent(refName, 1, 0);
		mainInfo.addComponent(Role, 2, 0);
		mainInfo.addComponent(role, 3, 0);

		mainInfo.addComponent(OfferCounterparty, 0, 1);
		mainInfo.addComponent(offerCounterparty, 1, 1);

		mainInfo.addComponent(Counterparty, 0, 3);
		mainInfo.addComponent(counterparty, 1, 3);
		mainInfo.addComponent(RegardCounterparty, 0, 4);
		mainInfo.addComponent(regardCounterparty, 1, 4);

		mainInfo.addComponent(Scounterparty, 0, 5);
		mainInfo.addComponent(scounterparty, 1, 5);
		mainInfo.addComponent(Icounterparty, 0, 2);
		mainInfo.addComponent(icounterparty, 1, 2);

		mainInfo.addComponent(Broker, 4, 2);
		mainInfo.addComponent(broker, 5, 2);
		mainInfo.addComponent(ContractDate, 2, 1);
		mainInfo.addComponent(contractDate, 3, 1);
		mainInfo.addComponent(OfferConfirmationDate, 2, 3);
		mainInfo.addComponent(offerConfirmationDate, 3, 3);
		mainInfo.addComponent(createDateLabel, 4, 3);
		mainInfo.addComponent(createDate, 5, 3);
		mainInfo.addComponent(ContractType, 4, 1);
		mainInfo.addComponent(contractType, 5, 1);
		mainInfo.addComponent(LongTermAmount, 2, 4);
		mainInfo.addComponent(longTermAmount, 3, 4);
		mainInfo.addComponent(CounterpartyRef, 4, 4);
		mainInfo.addComponent(counterpartyRef, 5, 4);
		mainInfo.addComponent(Trader, 2, 2);
		mainInfo.addComponent(trader, 3, 2);

		mainInfo.addComponent(PaymentTerms, 4, 0);
		mainInfo.addComponent(paymentTerm, 5, 0);
		mainInfo.addComponent(PaymentDueDate, 2, 5);
		mainInfo.addComponent(paymentDueDate, 3, 5);
		mainInfo.addComponent(CiqDueDateLabel, 4, 5);
		mainInfo.addComponent(ciqDueDateLabel, 5, 5);

		// *********************** Line 8 **************************************
		// Payment Terms Remarks
		Label PaymentTermsRemarksLabel = new Label(StringConstants.PAYMENT_TERMS_REMARKS + ":");
		PaymentTermsRemarksLabel.addStyleName("erp-control-label");
		mainInfo.addComponent(PaymentTermsRemarksLabel, 0, 6);
		paymentTermsRemarksLabel = new Label();
		paymentTermsRemarksLabel.addStyleName("erp-form-control");
		mainInfo.addComponent(paymentTermsRemarksLabel, 1, 6, 5, 6);

		// *********************** Line 9 **************************************
		// Strategy
		// Label StrategyLabel = new Label(StringConstants.STRATEGYY + ":");
		// StrategyLabel.addStyleName("erp-control-label");
		// mainInfo.addComponent(StrategyLabel, 0, 8);
		// strategyLabel = new Label();
		// strategyLabel.addStyleName("erp-form-control");
		// mainInfo.addComponent(strategyLabel, 1, 8, 5, 8);

		// *********************** Line 10 ************************************
		// Additional Remarks
		Label AdditionalRemarksLabel = new Label(StringConstants.ADDITIONAL_REMARKS + ":");
		AdditionalRemarksLabel.addStyleName("erp-control-label");
		mainInfo.addComponent(AdditionalRemarksLabel, 0, 7);
		additionalRemarksLabel = new Label();
		additionalRemarksLabel.addStyleName("erp-form-control");
		mainInfo.addComponent(additionalRemarksLabel, 1, 7, 5, 7);

		// ...................................
		// 自定义容器
		ERPPanel basicInfoPanel = new ERPPanel();
		basicInfoPanel.setHeader(StringConstants.Main_BASIC_INFO);
		mainLayout.addComponent(basicInfoPanel);
		mainLayout.setExpandRatio(basicInfoPanel, 1.0f);
		// gridview
		GridLayout basicInfo = new GridLayout(2, 3);
		basicInfo.addStyleName("erp-form-view");
		basicInfo.setWidth("100%");
		basicInfo.setColumnExpandRatio(0, 1f);
		basicInfo.setColumnExpandRatio(1, 1.5f);

		basicInfoPanel.addBodyContent(basicInfo);

		basicInfo.addComponent(Status, 0, 0);
		basicInfo.addComponent(status, 1, 0);

		basicInfo.addComponent(OperationUser, 0, 1);
		basicInfo.addComponent(operationUser, 1, 1);

		basicInfo.addComponent(CostCenter, 0, 2);
		basicInfo.addComponent(costCenter, 1, 2);

	}

	// 初始化数据
	@SuppressWarnings("unchecked")
	public void initDate(Contract initContract) {
		this.contract = initContract;
		this.amendContract = null;

		// Amend状态的合同 需要从数据库中重新取得最新的信息,防止修改后 直接显示修改效果

		if (contract.getStatusId().getId() == ItemConstants.CONTRACT_STATUS_ContractAmend
				|| contract.getStatusId().getId() == ItemConstants.CONTRACT_STATUS_ContractAmendPost
				|| contract.getStatusId().getId() == ItemConstants.CONTRACT_STATUS_ContractAmendReject) {
			this.amendContract = contractAmendService.findOne(contract.getId());
			this.contract = contractService.findById(contract.getId());
		}

		mainInfoLayout.removeAllComponents();
		buildMainInfo();
		mainInfoPanel.removeAllHeaderComponents();
		mainInfoPanel.addHeaderComponents(Edit);
		mainInfoPanel.addHeaderComponents(amend);
		mainInfoPanel.addHeaderComponents(amendPost);
		mainInfoPanel.addHeaderComponents(cancelPost);
		mainInfoPanel.addHeaderComponents(amendCancel);
		mainInfoPanel.addHeaderComponents(ConSubmit);
		mainInfoPanel.addHeaderComponents(ConCancel);
		mainInfoPanel.addHeaderComponents(StatusSigned);
		mainInfoPanel.addHeaderComponents(StatusFulfilled);
		mainInfoPanel.addBottomComponents(commAdd, "left");

		if (contract.getRoleId().getId() == ItemConstants.ITEM_ROLE_SELLER) {
			Scounterparty.setValue(StringConstants.LC_ISSUER + ":");
		} else {
			Scounterparty.setValue(StringConstants.LC_BENEFICIARY + ":");
		}

		//
		updateTable();
		// 初始化主项信息
		SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");

		refName.setValue(contract.getContractId());

		if (contract.getRoleId() != null)
			role.setValue(contract.getRoleId().getName());

		if (contract.getStatusId().getId() == ItemConstants.CONTRACT_STATUS_ContractCancel) {
			restoreSubmit.setVisible(true);
			restoreSubmit.addClickListener(e -> {
				ContractStatus draftStatus = new ContractStatus();
				draftStatus.setId(ItemConstants.CONTRACT_STATUS_ContractDraft);
				contract.setStatusId(draftStatus);
				contract.setUpdateBy(getCurrentUser());
				contract.setUpdateTime(new Date());
				contractService.save(contract);

				UI.getCurrent().getNavigator().navigateTo(ContractView.CONTRACT_VIEW);
				UI.getCurrent().getNavigator().getCurrentView();
			});
		} else {
			restoreSubmit.setVisible(false);
		}

		status.setValue(contract.getStatusId().getStatusName());
		counterpartyRef.setValue(contract.getCounterpartyRef());

		offerCounterparty.setContentMode(ContentMode.HTML);
		offerCounterparty.setValue(null);

		if (contract.getOfferCounterparty() != null) {
			String txt = contract.getOfferCounterparty().getCompanyCode();
			if (amendContract != null) {
				if (amendContract.getOfferCounterparty() != null) {
					String amendTxt = amendContract.getOfferCounterparty().getCompanyCode();
					offerCounterparty.setValue(this.getAmend(txt, amendTxt));
				} else {
					offerCounterparty.setValue(this.getAmend(txt, ""));
				}
			} else {
				offerCounterparty.setValue(txt);
			}
		}

		counterparty.setContentMode(ContentMode.HTML);
		counterparty.setValue(null);
		if (contract.getCounterpartyId() != null) {
			String txt = contract.getCounterpartyId().getCompanyCode();
			if (amendContract != null) {
				String amendTxt = amendContract.getCounterpartyId().getCompanyCode();
				counterparty.setValue(this.getAmend(txt, amendTxt));
			} else {
				counterparty.setValue(txt);
			}
		}
		// counterparty.setValue(contract.getCounterpartyId().getCompanyCode());

		scounterparty.setContentMode(ContentMode.HTML);
		scounterparty.setValue(null);
		if (contract.getShipCounterpartyId() != null) {
			String txt = contract.getShipCounterpartyId().getCompanyCode();
			if (amendContract != null) {
				String amendTxt = amendContract.getShipCounterpartyId().getCompanyCode();
				scounterparty.setValue(this.getAmend(txt, amendTxt));
			} else {
				scounterparty.setValue(txt);
			}
		}
		// scounterparty.setValue(contract.getShipCounterpartyId().getCompanyCode());

		icounterparty.setContentMode(ContentMode.HTML);
		icounterparty.setValue(null);
		if (contract.getInvoiceCounterpartyId() != null) {
			String txt = contract.getInvoiceCounterpartyId().getCompanyCode();
			if (amendContract != null) {
				String amendTxt = amendContract.getInvoiceCounterpartyId().getCompanyCode();
				icounterparty.setValue(this.getAmend(txt, amendTxt));
			} else {
				icounterparty.setValue(txt);
			}
		}
		// icounterparty.setValue(contract.getInvoiceCounterpartyId().getCompanyCode());

		regardCounterparty.setContentMode(ContentMode.HTML);
		regardCounterparty.setValue(null);
		if (contract.getRegardCounterpartyId() != null) {
			String txt = contract.getRegardCounterpartyId().getCompanyNameCn();
			if (amendContract != null) {
				String amendTxt = amendContract.getRegardCounterpartyId().getCompanyNameCn();
				regardCounterparty.setValue(this.getAmend(txt, amendTxt));

			} else {
				regardCounterparty.setValue(txt);
				if (StringUtils.isTrimEmpty(txt)) {
					regardCounterparty.setValue(contract.getRegardCounterpartyId().getCompanyName());
				}
			}
			// regardCounterparty.setValue(contract.getRegardCounterpartyId().getCompanyNameCn());

		}

		broker.setContentMode(ContentMode.HTML);
		broker.setValue(null);
		if (contract.getBroker() != null) {

			String txt = contract.getBroker().getCompanyCode();
			if (amendContract != null) {
				String amendTxt = amendContract.getBroker().getCompanyCode();
				broker.setValue(this.getAmend(txt, amendTxt));
			} else {
				broker.setValue(txt);
			}

			// broker.setValue(contract.getBroker().getCompanyCode());
		}

		contractDate.setContentMode(ContentMode.HTML);
		contractDate.setValue(null);
		String txt = "";
		String amendTxt = "";
		if (contract.getContractDate() != null) {
			txt = sdf.format(contract.getContractDate());
		} else {
			txt = "";
		}

		if (amendContract != null && amendContract.getContractDate() != null) {
			amendTxt = sdf.format(amendContract.getContractDate());
		} else {
			amendTxt = "";
		}

		contractDate.setValue(getAmend(txt, amendTxt));

		offerConfirmationDate.setContentMode(ContentMode.HTML);

		if (contract.getOfferConfirmationDate() != null) {
			txt = sdf.format(contract.getOfferConfirmationDate());
		} else {
			txt = "";
		}

		if (amendContract != null && amendContract.getOfferConfirmationDate() != null) {
			amendTxt = sdf.format(amendContract.getOfferConfirmationDate());
		} else {
			amendTxt = "";
		}
		offerConfirmationDate.setValue(getAmend(txt, amendTxt));

		createDate.setValue(null);
		if (contract.getCreateTime() != null) {
			createDate.setValue(sdf.format(contract.getCreateTime()));
		}

		contractType.setContentMode(ContentMode.HTML);
		contractType.setValue(null);
		txt = "";
		amendTxt = "";
		if (contract.getContractTypeId() != null) {

			txt = contract.getContractTypeId().getName();
			if (amendContract != null) {
				amendTxt = amendContract.getContractTypeId().getName();
				contractType.setValue(this.getAmend(txt, amendTxt));
			} else {
				contractType.setValue(txt);
			}

			if (txt.startsWith("LTC")) {
				LongTermAmount.setValue("Long Term Amount:");
				longTermAmount.setValue(NumberUtils.doubleToString(contract.getLongTermAmount()));
			}
		}
		// contractType.setValue(contract.getContractTypeId().getName());

		ciqDueDateLabel.setContentMode(ContentMode.HTML);
		ciqDueDateLabel.setValue(null);

		if (contract.getCiqDueDate() != null) {
			txt = contract.getCiqDueDate().toString();
			// ciqDueDateLabel.setValue(contract.getCiqDueDate().toString());
		} else {
			txt = "";
		}

		if (amendContract != null && amendContract.getCiqDueDate() != null) {
			amendTxt = amendContract.getCiqDueDate().toString();
		} else {
			amendTxt = "";
		}
		ciqDueDateLabel.setValue(this.getAmend(txt, amendTxt) + " Days");

		txt = "";
		amendTxt = "";
		trader.setValue(null);
		trader.setContentMode(ContentMode.HTML);
		if (contract.getTraderId() != null) {
			txt = contract.getTraderId().getUserid();
			if (amendContract != null) {
				amendTxt = amendContract.getTraderId().getUserid();
				trader.setValue(this.getAmend(txt, amendTxt));
			} else {
				trader.setValue(txt);
			}

			// trader.setValue(contract.getTraderId().getUserid());
		}

		txt = "";
		amendTxt = "";
		costCenter.setValue(null);
		costCenter.setContentMode(ContentMode.HTML);

		if (contract.getCostCenter() != null) {
			txt = contract.getCostCenter().getName();
			if (amendContract != null) {
				amendTxt = amendContract.getCostCenter().getName();
				costCenter.setValue(this.getAmend(txt, amendTxt));
			} else {
				costCenter.setValue(txt);
			}
			// costCenter.setValue(contract.getCostCenter().getName());
		}

		txt = "";
		amendTxt = "";
		operationUser.setValue(null);
		operationUser.setContentMode(ContentMode.HTML);
		if (contract.getOperationUserId() != null) {
			txt = contract.getOperationUserId().getUserid();
			if (amendContract != null) {
				amendTxt = amendContract.getOperationUserId().getUserid();
				operationUser.setValue(this.getAmend(txt, amendTxt));
			} else {
				operationUser.setValue(txt);
			}
			// operationUser.setValue(contract.getOperationUserId().getUserid());
		}

		// zcx 初始化显示
		paymentDueDate.setValue(null);
		paymentDueDate.setContentMode(ContentMode.HTML);
		txt = "";
		amendTxt = "";
		if (contract.getPaymentDueDate() != null) {
			String name = contract.getPaymentDueDate();
			String preName = name.substring(0, 2);
			String lastName = name.substring(2, name.length());
			;
			if (preName.equals("LD")) {
				txt = lastName + " days after B/L Issue Date";
			} else if (preName.equals("CD")) {
				txt = lastName + " days after Contract Date";
			} else if (preName.equals("DD")) {
				txt = "Determine the date " + lastName;
			} else if (preName.equals("BD")) {
				txt = lastName + " days before Laycan Start";
			}
		}
		if (amendContract != null) {
			if (amendContract.getPaymentDueDate() != null) {
				String name = amendContract.getPaymentDueDate();
				String preName = name.substring(0, 2);
				String lastName = name.substring(2, name.length());
				;
				if (preName.equals("LD")) {
					amendTxt = lastName + " days after B/L Issue Date";
				} else if (preName.equals("CD")) {
					amendTxt = lastName + " days after Contract Date";
				} else if (preName.equals("DD")) {
					amendTxt = "Determine the date " + lastName;
				} else if (preName.equals("BD")) {
					txt = lastName + " days before Laycan Start";
				}
			} else {
				amendTxt = " ";
			}
		} else {
			amendTxt = "";
		}
		paymentDueDate.setValue(this.getAmend(txt, amendTxt));

		txt = "";
		amendTxt = "";
		paymentTerm.setValue(null);
		paymentTerm.setContentMode(ContentMode.HTML);
		if (contract.getPaymentTermId() != null) {

			txt = contract.getPaymentTermId().getName();
			if (amendContract != null) {
				amendTxt = amendContract.getPaymentTermId().getName();
				paymentTerm.setValue(this.getAmend(txt, amendTxt));
			} else {
				paymentTerm.setValue(txt);
			}

		}

		// 根据paymentterm的值来定义label的值sj
		if (paymentTerm.getValue() != null && !paymentTerm.getValue().equals("")) {
			if (paymentTerm.getValue().equals("L/C")) {
				PaymentDueDate.setValue(StringConstants.LATEST_LC_ISSUE_DATE + ":");
			} else {
				PaymentDueDate.setValue(StringConstants.LATEST_PAYMENT_DUE_DATE + ":");
			}
		} else {
			PaymentDueDate.setValue(StringConstants.LATEST_LC_ISSUE_DATE + ":");
		}

		txt = "";
		amendTxt = "";
		paymentTermsRemarksLabel.setValue(null);
		paymentTermsRemarksLabel.setContentMode(ContentMode.HTML);
		if (contract.getPaymentTermsRemarks() != null) {
			txt = contract.getPaymentTermsRemarks();
		}
		if (amendContract != null && amendContract.getPaymentTermsRemarks() != null) {
			amendTxt = amendContract.getPaymentTermsRemarks();
		}
		paymentTermsRemarksLabel.setValue(this.getAmend(txt, amendTxt));

		txt = "";
		amendTxt = "";
		// strategyLabel.setValue(null);
		// strategyLabel.setContentMode(ContentMode.HTML);
		// if (contract.getStrategy() != null) {
		// txt = contract.getStrategy();
		// } else {
		// txt = "";
		// }
		//
		// if (amendContract != null && amendContract.getStrategy() != null) {
		// amendTxt = amendContract.getStrategy();
		// }
		// strategyLabel.setValue(this.getAmend(txt, amendTxt));

		additionalRemarksLabel.setValue(null);
		additionalRemarksLabel.setContentMode(ContentMode.HTML);
		if (contract.getAdditionalRemarks() != null) {
			txt = contract.getAdditionalRemarks();
		} else {
			txt = "";
		}

		if (amendContract != null && amendContract.getAdditionalRemarks() != null) {
			amendTxt = amendContract.getAdditionalRemarks();
		} else {
			amendTxt = "";
		}

		additionalRemarksLabel.setValue(this.getAmend(txt, amendTxt));

		// 根据合同的状态控制可操作的功能
		if (contract.getStatusId().getId() == ItemConstants.CONTRACT_STATUS_ContractDraft
				|| contract.getStatusId().getId() == ItemConstants.CONTRACT_STATUS_ContractRejected) {
			Edit.setVisible(true);
			amend.setVisible(false);
			amendCancel.setVisible(false);
			amendPost.setVisible(false);
			ConSubmit.setVisible(true);
			commAdd.setVisible(true);
			upload.setEnabled(true);
			ConCancel.setVisible(true);
			StatusSigned.setVisible(false);
			StatusFulfilled.setVisible(false);
			StatusClosed.setVisible(false);
			cancelPost.setVisible(false);
		} else if (contract.getStatusId().getId() == ItemConstants.CONTRACT_STATUS_ContractConfirmed) {
			Edit.setVisible(true);
			amend.setVisible(true);
			amendCancel.setVisible(false);
			amendPost.setVisible(false);
			upload.setEnabled(true);
			StatusSigned.setVisible(true);
			StatusFulfilled.setVisible(false);
			StatusClosed.setVisible(false);
			ConCancel.setVisible(false);
			ConSubmit.setVisible(false);
			commAdd.setVisible(false);
			cancelPost.setVisible(false);
		} else if (contract.getStatusId().getId() == ItemConstants.CONTRACT_STATUS_ContractSigned) {
			Edit.setVisible(false);
			amend.setVisible(true);
			amendCancel.setVisible(false);
			amendPost.setVisible(false);
			upload.setEnabled(true);
			StatusSigned.setVisible(false);
			ConCancel.setVisible(false);
			ConSubmit.setVisible(false);
			commAdd.setVisible(false);
			StatusFulfilled.setVisible(true);
			cancelPost.setVisible(false);
		} else if (contract.getStatusId().getId() == ItemConstants.CONTRACT_STATUS_ContractAmend
				|| contract.getStatusId().getId() == ItemConstants.CONTRACT_STATUS_ContractAmendReject) {
			StatusClosed.setVisible(false);
			amend.setVisible(false);
			amendPost.setVisible(true);
			amendCancel.setVisible(true);
			Edit.setVisible(true);
			upload.setEnabled(true);
			commAdd.setVisible(true);
			StatusFulfilled.setVisible(false);
			StatusSigned.setVisible(false);
			ConCancel.setVisible(false);
			ConSubmit.setVisible(false);
			cancelPost.setVisible(false);
		} else if (contract.getStatusId().getId() == ItemConstants.CONTRACT_STATUS_ContractFulfill) {
			Edit.setVisible(false);
			upload.setEnabled(false);
			StatusSigned.setVisible(false);
			ConCancel.setVisible(false);
			amendCancel.setVisible(false);
			ConSubmit.setVisible(false);
			commAdd.setVisible(false);
			StatusFulfilled.setVisible(false);
			StatusClosed.setVisible(true);
			amend.setVisible(true);
			amendPost.setVisible(false);
			cancelPost.setVisible(false);
		} else if (contract.getStatusId().getId() == ItemConstants.CONTRACT_STATUS_ContractPosted){
			cancelPost.setVisible(true);
			Edit.setVisible(false);
			amend.setVisible(false);
			amendPost.setVisible(false);
			ConSubmit.setVisible(false);
			commAdd.setVisible(false);
			upload.setEnabled(false);
			ConCancel.setVisible(false);
			StatusSigned.setVisible(false);
			amendCancel.setVisible(false);
			StatusFulfilled.setVisible(false);
			StatusClosed.setVisible(false);
		}else {
			cancelPost.setVisible(false);
			Edit.setVisible(false);
			amend.setVisible(false);
			amendPost.setVisible(false);
			ConSubmit.setVisible(false);
			commAdd.setVisible(false);
			upload.setEnabled(false);
			ConCancel.setVisible(false);
			StatusSigned.setVisible(false);
			amendCancel.setVisible(false);
			StatusFulfilled.setVisible(false);
			StatusClosed.setVisible(false);
		}

		Item contractEvent = new Item();
		contractEvent.setId(ItemConstants.ITEM_CONTRACT);

		ContractShipmentEvent contractShipmentEvent = contractShipmentEventService.findByContractAndEventId(contract,
				contractEvent);

		contractEventFileList.clear();

		if (contractShipmentEvent != null && contractShipmentEvent.getContractEventFileList() != null) {
			for (ContractEventFile contractEventFile : contractShipmentEvent.getContractEventFileList()) {
				contractEventFileList.add(contractEventFile);
			}
			contractEventFileContainer.removeAllItems();
			contractEventFileContainer.addAll(contractEventFileList);
		} else {
			contractEventFileContainer.removeAllItems();
		}

		table.setPageLength(table.getItemIds().size());

		// 初始化子项资源
		List<Contractresource> resourceList = contractresourceService.findByContract(contract);
		commodityLayout.removeAllComponents();
		if (resourceList.size() > 0) {
			int i = 1;
			for (Contractresource resourceItem : resourceList) {
				List<ContractResourcePriceAmend> amendProvisionalPriceList = null;
				List<ContractResourcePriceAmend> amendFinalPriceList = null;

				ContractresourceAmend amendResource = null;

				if (contract.getStatusId().getId() == ItemConstants.CONTRACT_STATUS_ContractAmend
						|| contract.getStatusId().getId() == ItemConstants.CONTRACT_STATUS_ContractAmendPost
						|| contract.getStatusId().getId() == ItemConstants.CONTRACT_STATUS_ContractAmendReject) {
					amendResource = contractresourceAmendService.findOne(resourceItem.getId());
				}

				if (amendResource != null) {
					amendProvisionalPriceList = contractResourcePriceAmendService
							.findByResourceIdType(resourceItem.getId(), ItemConstants.ITEM_PROVISIONAL_PRICE);
					amendFinalPriceList = contractResourcePriceAmendService.findByResourceIdType(resourceItem.getId(),
							ItemConstants.ITEM_FINAL_PRICE);
				}

				SimpleDateFormat sdfhms = new SimpleDateFormat("yyyy-MM-dd");
				// 自定义容器
				ERPPanel commodityInfoPanel = new ERPPanel();
				// commodityInfoPanel.addStyleName("erp-mr-10");
				commodityInfoPanel.setCaption(StringConstants.COMMODITY_DESCRIPTION);
				
				String resourceRefTxt = "";

				if (contract.getRoleId() != null && contract.getRoleId().getId() != null
						&& contract.getRoleId().getId().intValue() == ItemConstants.ITEM_ROLE_SELLER) {
					StringBuffer sb = new StringBuffer();
					sb.append("Batch").append(i).append(":").append(resourceItem.getResourceRef())
							.append(" ResourceID: <").append(resourceItem.getCounterpartyResource() == null ? ""
									: resourceItem.getCounterpartyResource().getResourceRef())
							.append(">");
					resourceRefTxt = sb.toString();
				} else{
					resourceRefTxt = "Resource" + i + ": " + resourceItem.getResourceRef();
				}
				
				if(amendResource != null){
					String resourceAmendRefTxt = "";
					if (contract.getRoleId() != null && contract.getRoleId().getId() != null
							&& contract.getRoleId().getId().intValue() == ItemConstants.ITEM_ROLE_SELLER) {
						StringBuffer sb = new StringBuffer();
						sb.append("Batch").append(i).append(":").append(amendResource.getResourceRef())
								.append(" ResourceID: <").append(amendResource.getCounterpartyResource() == null ? ""
										: amendResource.getCounterpartyResource().getResourceRef())
								.append(">");
						resourceAmendRefTxt = sb.toString();
					} else{
						resourceAmendRefTxt = "Resource" + i + ": " + amendResource.getResourceRef();
					}
					
					//resourceRefTxt = this.getAmend(resourceRefTxt,resourceAmendRefTxt);
					resourceRefTxt = resourceAmendRefTxt;
				}
				
				commodityInfoPanel.setHeader(resourceRefTxt);
				
				commodityLayout.addComponent(commodityInfoPanel);

				// gridview
				GridLayout commodityInfo = new GridLayout(4, 21);
				commodityInfo.addStyleName("erp-form-view");
				commodityInfo.setWidth("100%");
				// commodityInfo.setSpacing(true);
				commodityInfoPanel.addBodyContent(commodityInfo);

				// ************* Line 1 *****************
				Label Commodity = new Label(StringConstants.COMMODITY + ":");
				Commodity.addStyleName("erp-control-label");
				Label CommodityValue = new Label();
				CommodityValue.setContentMode(ContentMode.HTML);
				String commodityTxt = "";
				if (resourceItem.getCommodity() != null && resourceItem.getCommodity().getGroup() != null) {
					commodityTxt = resourceItem.getCommodity().getGroup().getName();
					// CommodityValue.setValue(resourceItem.getCommodity().getGroup().getName());
				}

				if (amendResource != null && amendResource.getCommodity() != null
						&& amendResource.getCommodity().getGroup() != null && !commodityTxt.equals("")) {
					commodityTxt = this.getAmend(commodityTxt, amendResource.getCommodity().getGroup().getName());
				}

				CommodityValue.setValue(commodityTxt);

				CommodityValue.addStyleName("erp-form-control");

				Label Brand = new Label(StringConstants.Brand + ":");
				Brand.addStyleName("erp-control-label");
				Label BrandValue = new Label();
				BrandValue.setContentMode(ContentMode.HTML);

				if (resourceItem.getCommodity() != null) {
					txt = resourceItem.getCommodity().getName();
					amendTxt = "";
					if (amendResource != null && amendResource.getCommodity() != null) {
						amendTxt = amendResource.getCommodity().getName();
					}
					BrandValue.setValue(this.getAmend(txt, amendTxt));
				}
				BrandValue.addStyleName("erp-form-control");

				// ************* Line 2 *****************
				Label commodityNameCn = new Label(StringConstants.Commodity_CN + ":");
				commodityNameCn.addStyleName("erp-control-label");
				Label commodityNameCnValue = new Label(
						resourceItem.getCommodity() == null ? "" : resourceItem.getCommodity().getCnName());
				commodityNameCnValue.addStyleName("erp-form-control");

				Label Quantity = new Label(StringConstants.QUANTITY + ":");
				Quantity.addStyleName("erp-control-label");
				Label QuantityValue = new Label(NumberUtils.doubleToString(new Double(resourceItem.getQuantity())));
				QuantityValue.addStyleName("erp-form-control");

				String quantityTxt = resourceItem.getQuantity().toString();
				QuantityValue.setContentMode(ContentMode.HTML);

				QuantityValue.setValue(quantityTxt);

				if (amendResource != null && amendResource.getQuantity() != null
						&& !amendResource.getQuantity().equals(resourceItem.getQuantity())) {
					QuantityValue.setValue(this.getAmend(quantityTxt, amendResource.getQuantity().toString()));
				}

				Label Tolerance = new Label();
				Tolerance.setContentMode(ContentMode.HTML);

				txt = "+" + new Double(resourceItem.getTolerancePlus()).toString() + "%/-"
						+ new Double(resourceItem.getToleranceMinus()).toString() + "%";
				amendTxt = "";
				if (amendResource != null) {
					amendTxt = "+" + new Double(amendResource.getTolerancePlus()).toString() + "%/-"
							+ new Double(amendResource.getToleranceMinus()).toString() + "%";
				}
				Tolerance.setValue(this.getAmend(txt, amendTxt));

				Tolerance.addStyleName("erp-form-control");

				// ************* Line 3 *****************
				Label unitform = new Label(StringConstants.Unit + ":");
				unitform.addStyleName("erp-control-label");
				Label unit = new Label();
				unit.setContentMode(ContentMode.HTML);
				txt = resourceItem.getUint() == null ? "" : resourceItem.getUint().getName();
				amendTxt = "";

				if (amendResource != null) {
					amendTxt = amendResource.getUint() == null ? " " : amendResource.getUint().getName();
				}
				unit.setValue(this.getAmend(txt, amendTxt));

				unit.addStyleName("erp-form-control");

				Label currency = new Label(StringConstants.Currency + ":");
				currency.addStyleName("erp-control-label");
				Label cuurencyValue = new Label();
				cuurencyValue.setContentMode(ContentMode.HTML);

				txt = resourceItem.getCurrency() == null ? "" : resourceItem.getCurrency().getName();
				amendTxt = "";
				if (amendResource != null) {
					amendTxt = amendResource.getCurrency() == null ? " " : amendResource.getCurrency().getName();
				}
				cuurencyValue.setValue(this.getAmend(txt, amendTxt));

				cuurencyValue.addStyleName("erp-form-control");

				// ************* Line 4 *****************

				Label priceshortform = new Label(StringConstants.Price_Short_Form + ":");
				priceshortform.addStyleName("erp-control-label");
				Label priceshortformValue = new Label();
				priceshortformValue.setContentMode(ContentMode.HTML);
				txt = resourceItem.getPriceDetail();
				amendTxt = "";
				if (amendResource != null) {
					amendTxt = amendResource.getPriceDetail();
				}
				priceshortformValue.setValue(this.getAmend(txt, amendTxt));

				priceshortformValue.addStyleName("erp-form-control");

				// ************* Line 5 *****************
				Label priceformula = new Label(StringConstants.Price_Details + ":");
				priceformula.addStyleName("erp-control-label");
				Label priceformulaValue = new Label();
				amendTxt = "";
				txt = resourceItem.getPriceFormula();
				if (amendResource != null) {
					amendTxt = amendResource.getPriceFormula();
				}
				priceformulaValue.setContentMode(ContentMode.HTML);
				priceformulaValue.setValue(this.getAmend(txt, amendTxt));

				priceformulaValue.addStyleName("erp-form-control");

				// ************* Line 6 *****************
				// Laycan Start Date
				Label laycanStartDateLabel = new Label(StringConstants.Laycan_Start_Date + ":");
				laycanStartDateLabel.addStyleName("erp-control-label");

				Label laycanStartDateValue = new Label();
				laycanStartDateValue.setContentMode(ContentMode.HTML);
				txt = "";
				amendTxt = "";
				if (resourceItem.getLaycanStartDate() != null) {
					txt = sdfhms.format(resourceItem.getLaycanStartDate());
				}
				if (amendResource != null) {
					if (amendResource.getLaycanStartDate() != null) {
						amendTxt = sdfhms.format(amendResource.getLaycanStartDate());
					} else {
						amendTxt = " ";
					}
				}
				laycanStartDateValue.setValue(this.getAmend(txt, amendTxt));

				laycanStartDateValue.addStyleName("erp-form-control");

				// Laycan End Date
				Label laycanEndDateLabel = new Label(StringConstants.Laycan_End_Date + ":");
				laycanEndDateLabel.addStyleName("erp-control-label");
				Label laycanEndDateValue = new Label();
				laycanEndDateValue.setContentMode(ContentMode.HTML);
				txt = "";
				amendTxt = "";
				if (resourceItem.getLaycanEndDate() != null) {
					txt = sdfhms.format(resourceItem.getLaycanEndDate());
				}
				if (amendResource != null) {
					if (amendResource.getLaycanEndDate() != null) {
						amendTxt = sdfhms.format(amendResource.getLaycanEndDate());
					} else {
						amendTxt = " ";
					}
				}
				laycanEndDateValue.setValue(this.getAmend(txt, amendTxt));

				laycanEndDateValue.addStyleName("erp-form-control");

				// ************* Line 7 *****************
				// Load Port
				Label loadPortLabel = new Label(StringConstants.Load_Port + ":");
				loadPortLabel.addStyleName("erp-control-label");
				Label loadPortValue = new Label();

				loadPortValue.setContentMode(ContentMode.HTML);

				txt = resourceItem.getLoadPort() == null ? "" : resourceItem.getLoadPort().getName();
				amendTxt = "";
				if (amendResource != null) {
					amendTxt = resourceItem.getLoadPort() == null ? " " : resourceItem.getLoadPort().getName();
				}

				loadPortValue.setValue(this.getAmend(txt, amendTxt));

				loadPortValue.addStyleName("erp-form-control");

				// Load Start Date
				// Label loadStartDateValueLabel = new Label("Load Start
				// Date:");
				// loadStartDateValueLabel.addStyleName("erp-control-label");
				// Label loadStartDateValue;
				// if (resourceItem.getLoadDateStart() != null)
				// loadStartDateValue = new
				// Label(sdfhms.format(resourceItem.getLoadDateStart()));
				// else
				// loadStartDateValue = new Label();
				// loadStartDateValue.addStyleName("erp-form-control");

				// Load End Date
				// Label loadEndDateValueLabel = new Label("Load End Date:");
				// loadEndDateValueLabel.addStyleName("erp-control-label");
				// Label loadEndDateValue;
				// if (resourceItem.getLoadDateEnd() != null)
				// loadEndDateValue = new
				// Label(sdfhms.format(resourceItem.getLoadDateEnd()));
				// else
				// loadEndDateValue = new Label();
				// loadEndDateValue.addStyleName("erp-form-control");

				// Discharging Port
				Label dischargingPortLabel = new Label(StringConstants.Discharging_Port + ":");
				dischargingPortLabel.addStyleName("erp-control-label");
				Label dischargingPortValue = new Label();
				dischargingPortValue.setContentMode(ContentMode.HTML);

				txt = resourceItem.getDischargingPort() == null ? "" : resourceItem.getDischargingPort().getName();
				amendTxt = "";

				if (amendResource != null) {
					amendTxt = amendResource.getDischargingPort() == null ? " "
							: amendResource.getDischargingPort().getName();
				}
				dischargingPortValue.setValue(this.getAmend(txt, amendTxt));

				dischargingPortValue.addStyleName("erp-form-control");

				// Discharge End Date
				// Label dischargeEndDateValueLabel = new Label("Discharge End
				// Date:");
				// dischargeEndDateValueLabel.addStyleName("erp-control-label");
				// Label dischargeEndDateValue;
				// if (resourceItem.getUnloadDateEnd() != null)
				// dischargeEndDateValue = new
				// Label(sdfhms.format(resourceItem.getUnloadDateEnd()));
				// else
				// dischargeEndDateValue = new Label();
				// dischargeEndDateValue.addStyleName("erp-form-control");

				// ************* Line 8 *****************
				// Incoterms
				Label incotermsLabel = new Label(StringConstants.Incoterms + ":");
				incotermsLabel.addStyleName("erp-control-label");
				Label incotermsValue = new Label();
				incotermsValue.setContentMode(ContentMode.HTML);
				txt = resourceItem.getIncoterms() == null ? "" : resourceItem.getIncoterms().getName();
				amendTxt = "";

				if (amendResource != null) {
					amendTxt = amendResource.getIncoterms() == null ? " " : amendResource.getIncoterms().getName();
				}
				incotermsValue.setValue(this.getAmend(txt, amendTxt));

				incotermsValue.addStyleName("erp-form-control");
				incotermsValue.setWidth("100%");

				// Settlement
				Label settlementLabel = new Label(StringConstants.Weight_Settlement + ":");
				settlementLabel.addStyleName("erp-control-label");
				Label settlementValue = new Label();
				settlementValue.setContentMode(ContentMode.HTML);

				txt = resourceItem.getSettlement() == null ? "" : resourceItem.getSettlement().getName();
				amendTxt = "";

				if (amendResource != null) {
					amendTxt = amendResource.getSettlement() == null ? " " : amendResource.getSettlement().getName();
				}
				settlementValue.setValue(this.getAmend(txt, amendTxt));

				settlementValue.addStyleName("erp-form-control");
				settlementValue.setWidth("100%");

				Label priceUintLabel = new Label(StringConstants.Unit_Settlement + ":");
				priceUintLabel.addStyleName("erp-control-label");
				Label priceUintValue = new Label();
				priceUintValue.setContentMode(ContentMode.HTML);
				txt = resourceItem.getPriceUint() == null ? "" : resourceItem.getPriceUint().getName();
				amendTxt = "";

				if (amendResource != null) {
					amendTxt = amendResource.getPriceUint() == null ? " " : amendResource.getPriceUint().getName();
				}
				priceUintValue.setValue(this.getAmend(txt, amendTxt));

				priceUintValue.addStyleName("erp-form-control");
				priceUintValue.setWidth("100%");

				Label feSettlementLabel = new Label(StringConstants.Fe_Settlement + ":");
				feSettlementLabel.addStyleName("erp-control-label");
				Label feSettlementValue = new Label();
				feSettlementValue.setContentMode(ContentMode.HTML);
				txt = resourceItem.getFeSettlement() == null ? "" : resourceItem.getFeSettlement().getName();
				amendTxt = "";
				if (amendResource != null) {
					amendTxt = amendResource.getFeSettlement() == null ? " "
							: amendResource.getFeSettlement().getName();
				}
				feSettlementValue.setValue(this.getAmend(txt, amendTxt));

				feSettlementValue.addStyleName("erp-form-control");
				feSettlementValue.setWidth("100%");

				Label chemicalSettlementLabel = new Label(StringConstants.Chemical_Settlement + ":");
				chemicalSettlementLabel.addStyleName("erp-control-label");
				Label chemicalSettlementValue = new Label();
				chemicalSettlementValue.setContentMode(ContentMode.HTML);
				txt = resourceItem.getChemicalSettlement() == null ? ""
						: resourceItem.getChemicalSettlement().getName();
				amendTxt = "";
				if (amendResource != null) {
					amendTxt = amendResource.getChemicalSettlement() == null ? " "
							: amendResource.getChemicalSettlement().getName();
				}

				chemicalSettlementValue.setValue(this.getAmend(txt, amendTxt));

				chemicalSettlementValue.addStyleName("erp-form-control");
				chemicalSettlementValue.setWidth("100%");

				// ************* Line 10 *****************
				// Floor Price Applicable:
				Label isFloorPriceLabel = new Label(StringConstants.Floor_Price_Applicable + ":");
				isFloorPriceLabel.addStyleName("erp-control-label");
				CheckBox isFloorPriceValue = new CheckBox();
				isFloorPriceValue.setEnabled(false);
				isFloorPriceValue.addStyleName("erp-checkbox");
				isFloorPriceValue.setWidth("100%");
				isFloorPriceValue
						.setValue(resourceItem.getIsFloorPrice() == null ? false : resourceItem.getIsFloorPrice());

				// ************* Line 11 *****************
				// Floor Price Details
				Label floorPriceDetailsLabel = new Label(StringConstants.Floor_Price_Details + ":");
				floorPriceDetailsLabel.addStyleName("erp-control-label");
				Label floorPriceDetailsValue = new Label();
				floorPriceDetailsValue.setContentMode(ContentMode.HTML);
				txt = resourceItem.getFloorPriceDetails() == null ? "" : resourceItem.getFloorPriceDetails();
				amendTxt = "";
				if (amendResource != null) {
					amendTxt = amendResource.getFloorPriceDetails() == null ? " "
							: amendResource.getFloorPriceDetails();
				}
				floorPriceDetailsValue.setValue(this.getAmend(txt, amendTxt));
				floorPriceDetailsValue.addStyleName("erp-form-control");
				floorPriceDetailsValue.setWidth("100%");

				// ************* Line 12 *****************
				// Notes
				Label memoLabel = new Label(StringConstants.Notes + ":");
				memoLabel.addStyleName("erp-control-label");
				Label memoValue = new Label();
				memoValue.setContentMode(ContentMode.HTML);
				txt = resourceItem.getMemo() == null ? "" : resourceItem.getMemo();
				amendTxt = "";

				if (amendResource != null) {
					amendTxt = amendResource.getMemo() == null ? " " : amendResource.getMemo();
				}
				memoValue.setValue(this.getAmend(txt, amendTxt));

				memoValue.addStyleName("erp-form-control");
				memoValue.setWidth("100%");

				// Turntime
				Label turntimeLabel = new Label(StringConstants.Turntime + ":");
				turntimeLabel.addStyleName("erp-control-label");
				Label turntimeValue = new Label();
				turntimeValue.setContentMode(ContentMode.HTML);
				txt = resourceItem.getTurntime() == null ? "" : resourceItem.getTurntime();
				amendTxt = "";

				if (amendResource != null) {
					amendTxt = amendResource.getTurntime() == null ? " " : amendResource.getTurntime();
				}
				turntimeValue.setValue(this.getAmend(txt, amendTxt));

				turntimeLabel.addStyleName("erp-form-control");

				// Demurrage Rate
				Label demurrageRateLabel = new Label(StringConstants.Demurrage_Rate + ":");
				demurrageRateLabel.addStyleName("erp-control-label");
				Label demurrageRateValue = new Label();
				demurrageRateValue.setContentMode(ContentMode.HTML);
				txt = resourceItem.getDemurrageRate() == null ? "" : resourceItem.getDemurrageRate().toString();
				amendTxt = "";
				if (amendResource != null) {
					amendTxt = amendResource.getDemurrageRate() == null ? " "
							: amendResource.getDemurrageRate().toString();
				}
				demurrageRateValue.setValue(this.getAmend(txt, amendTxt));
				demurrageRateLabel.addStyleName("erp-form-control");

				// Latest shipment Date
				Label latestShipmentDateLabel = new Label(StringConstants.Latest_shipment_Date + ":");
				latestShipmentDateLabel.addStyleName("erp-control-label");
				Label latestShipmentDateValue = new Label();
				latestShipmentDateValue.setContentMode(ContentMode.HTML);
				txt = "";
				amendTxt = "";
				if (resourceItem.getLatestShipmentDate() != null) {
					txt = sdfhms.format(resourceItem.getLatestShipmentDate());
				}
				if (amendResource != null) {
					if (amendResource.getLatestShipmentDate() != null) {
						amendTxt = sdfhms.format(amendResource.getLatestShipmentDate());
					} else {
						amendTxt = " ";
					}
				}
				latestShipmentDateValue.setValue(this.getAmend(txt, amendTxt));

				latestShipmentDateValue.addStyleName("erp-form-control");

				// Latest Arrival Date
				Label latestArrivalPeriodDateLabel = new Label(StringConstants.Latest_Arrival_Date + ":");
				latestArrivalPeriodDateLabel.addStyleName("erp-control-label");
				Label latestArrivalPeriodDateValue = new Label();
				latestArrivalPeriodDateValue.setContentMode(ContentMode.HTML);
				txt = "";
				amendTxt = "";
				if (resourceItem.getLatestArrivalPeriodDate() != null) {
					txt = sdfhms.format(resourceItem.getLatestArrivalPeriodDate());
				}
				if (amendResource != null) {
					if (amendResource.getLatestArrivalPeriodDate() != null) {
						amendTxt = sdfhms.format(amendResource.getLatestArrivalPeriodDate());
					} else {
						amendTxt = " ";
					}
				}
				latestArrivalPeriodDateValue.setValue(this.getAmend(txt, amendTxt));

				latestArrivalPeriodDateValue.addStyleName("erp-form-control");

				// latestLcDate
				Label latestLcDateLabel = new Label(StringConstants.LATEST_LC_DATE + ":");
				latestLcDateLabel.addStyleName("erp-control-label");
				Label latestLcDateValue = new Label();
				latestLcDateValue.setContentMode(ContentMode.HTML);
				txt = "";
				amendTxt = "";
				if (resourceItem.getLatestLcDate() != null) {
					txt = sdfhms.format(resourceItem.getLatestLcDate());
				}
				if (amendResource != null) {
					if (amendResource.getLatestLcDate() != null) {
						amendTxt = sdfhms.format(amendResource.getLatestLcDate());
					} else {
						amendTxt = " ";
					}
				}
				latestLcDateValue.setValue(this.getAmend(txt, amendTxt));

				latestLcDateValue.addStyleName("erp-form-control");

				// latestLcDateDesc
				Label latestLcDateDescLabel = new Label(StringConstants.LATEST_LC_DATE_DESC + ":");
				latestLcDateDescLabel.addStyleName("erp-control-label");
				Label latestLcDateDescValue = new Label();
				latestLcDateDescValue.setContentMode(ContentMode.HTML);

				txt = resourceItem.getLatestLcDateDesc() == null ? "" : resourceItem.getLatestLcDateDesc();
				amendTxt = "";
				if (amendResource != null) {
					amendTxt = amendResource.getLatestLcDateDesc() == null ? " " : amendResource.getLatestLcDateDesc();
				}
				latestLcDateDescValue.setValue(this.getAmend(txt, amendTxt));

				latestLcDateDescValue.addStyleName("erp-form-control");

				// latestCiqDate
				Label latestCiqDateLabel = new Label(StringConstants.LATEST_CIQ_DATE + ":");
				latestCiqDateLabel.addStyleName("erp-control-label");
				Label latestCiqDateValue = new Label();
				latestCiqDateValue.setContentMode(ContentMode.HTML);
				txt = "";
				amendTxt = "";
				if (resourceItem.getLatestCiqDate() != null) {
					txt = sdfhms.format(resourceItem.getLatestCiqDate());
				}
				if (amendResource != null) {
					if (amendResource.getLatestCiqDate() != null) {
						amendTxt = sdfhms.format(amendResource.getLatestCiqDate());
					} else {
						amendTxt = " ";
					}
				}
				latestCiqDateValue.setValue(this.getAmend(txt, amendTxt));

				latestCiqDateValue.addStyleName("erp-form-control");

				// latestCiqDateDesc
				Label latestCiqDateDescLabel = new Label(StringConstants.LATEST_CIQ_DATE_DESC + ":");
				latestCiqDateDescLabel.addStyleName("erp-control-label");
				Label latestCiqDateDescValue = new Label();
				latestCiqDateDescValue.setContentMode(ContentMode.HTML);
				txt = resourceItem.getLatestCiqDateDesc() == null ? "" : resourceItem.getLatestCiqDateDesc();
				amendTxt = "";
				if (amendResource != null) {
					amendTxt = amendResource.getLatestLcDateDesc() == null ? " " : amendResource.getLatestLcDateDesc();
				}
				latestCiqDateDescValue.setValue(this.getAmend(txt, amendTxt));

				latestCiqDateDescValue.addStyleName("erp-form-control");

				// preInsurance
				Label preInsuranceLabel = new Label(StringConstants.PRE_INSURANCE);
				preInsuranceLabel.addStyleName("erp-control-label");

				Label preInsuranceGroupValue = new Label();
				preInsuranceGroupValue.addStyleName("erp-form-control");
				if (resourceItem.getPreInsurance() != null && !resourceItem.getPreInsurance().equals("")) {
					if (resourceItem.getPreInsurance().equals("Yes")) {
						preInsuranceGroupValue.setValue("Yes");
					} else if (resourceItem.getPreInsurance().equals("No")) {
						preInsuranceGroupValue.setValue("No");
					}
				}

				commodityInfo.addComponent(Commodity, 0, 0);
				commodityInfo.addComponent(CommodityValue, 1, 0);
				commodityInfo.addComponent(Brand, 2, 0);
				commodityInfo.addComponent(BrandValue, 3, 0);
				commodityInfo.addComponent(commodityNameCn, 0, 1);
				commodityInfo.addComponent(commodityNameCnValue, 1, 1, 3, 1);
				commodityInfo.addComponent(Quantity, 0, 2);
				commodityInfo.addComponent(QuantityValue, 1, 2);
				commodityInfo.addComponent(Tolerance, 2, 2, 3, 2);
				commodityInfo.addComponent(unitform, 0, 3);
				commodityInfo.addComponent(unit, 1, 3);
				commodityInfo.addComponent(currency, 2, 3);
				commodityInfo.addComponent(cuurencyValue, 3, 3);
				commodityInfo.addComponent(priceshortform, 0, 4);
				commodityInfo.addComponent(priceshortformValue, 1, 4, 3, 4);
				commodityInfo.addComponent(priceformula, 0, 5);
				commodityInfo.addComponent(priceformulaValue, 1, 5, 3, 5);
				commodityInfo.addComponent(laycanStartDateLabel, 0, 6);
				commodityInfo.addComponent(laycanStartDateValue, 1, 6);
				commodityInfo.addComponent(laycanEndDateLabel, 2, 6);
				commodityInfo.addComponent(laycanEndDateValue, 3, 6);
				commodityInfo.addComponent(loadPortLabel, 0, 7);
				commodityInfo.addComponent(loadPortValue, 1, 7);
				commodityInfo.addComponent(latestShipmentDateLabel, 2, 7);
				commodityInfo.addComponent(latestShipmentDateValue, 3, 7);
				// commodityInfo.addComponent(loadStartDateValueLabel, 0, 9);
				// commodityInfo.addComponent(loadStartDateValue, 1, 9);
				// commodityInfo.addComponent(loadEndDateValueLabel, 2, 9);
				// commodityInfo.addComponent(loadEndDateValue, 3, 9);
				commodityInfo.addComponent(dischargingPortLabel, 0, 8);
				commodityInfo.addComponent(dischargingPortValue, 1, 8);
				// commodityInfo.addComponent(dischargeEndDateValueLabel, 2,
				// 10);
				// commodityInfo.addComponent(dischargeEndDateValue, 3, 10);
				commodityInfo.addComponent(latestArrivalPeriodDateLabel, 2, 8);
				commodityInfo.addComponent(latestArrivalPeriodDateValue, 3, 8);
				commodityInfo.addComponent(incotermsLabel, 0, 9);
				commodityInfo.addComponent(incotermsValue, 1, 9);
				commodityInfo.addComponent(settlementLabel, 0, 10);
				commodityInfo.addComponent(settlementValue, 1, 10);
				commodityInfo.addComponent(priceUintLabel, 2, 10);
				commodityInfo.addComponent(priceUintValue, 3, 10);
				commodityInfo.addComponent(feSettlementLabel, 0, 11);
				commodityInfo.addComponent(feSettlementValue, 1, 11);
				commodityInfo.addComponent(chemicalSettlementLabel, 2, 11);
				commodityInfo.addComponent(chemicalSettlementValue, 3, 11);
				commodityInfo.addComponent(isFloorPriceLabel, 0, 12);
				commodityInfo.addComponent(isFloorPriceValue, 1, 12, 3, 12);
				commodityInfo.addComponent(floorPriceDetailsLabel, 0, 13);
				commodityInfo.addComponent(floorPriceDetailsValue, 1, 13, 3, 13);
				commodityInfo.addComponent(memoLabel, 0, 14);
				commodityInfo.addComponent(memoValue, 1, 14, 3, 14);
				commodityInfo.addComponent(turntimeLabel, 0, 15);
				commodityInfo.addComponent(turntimeValue, 1, 15);
				commodityInfo.addComponent(demurrageRateLabel, 2, 15);
				commodityInfo.addComponent(demurrageRateValue, 3, 15);

				commodityInfo.addComponent(latestLcDateDescLabel, 0, 16);
				commodityInfo.addComponent(latestLcDateDescValue, 1, 16, 3, 16);
				commodityInfo.addComponent(latestCiqDateDescLabel, 0, 17);
				commodityInfo.addComponent(latestCiqDateDescValue, 1, 17, 3, 17);
				if (resourceItem.getContract().getRoleId().getId() == 2) {
					commodityInfo.addComponent(preInsuranceLabel, 0, 18);
					commodityInfo.addComponent(preInsuranceGroupValue, 1, 18);
				}
				// commodityLayout.addComponent(commodityInfo);
				// HorizontalLayout commoperation = new HorizontalLayout();
				// commodityLayout.addComponent(commoperation);
				// commoperation.setWidth("100%");

				Table provisionalPriceTable = new Table();

				provisionalPriceTable.addStyleName("erp-table erp-table-striped");
				if ((contract.getStatusId().getId() == ItemConstants.CONTRACT_STATUS_ContractAmend
						|| contract.getStatusId().getId() == ItemConstants.CONTRACT_STATUS_ContractAmendReject)
						&& amendResource != null && amendProvisionalPriceList != null) {
					provisionalPriceTable.addStyleName("erp-table erp-table-striped erp-table-border-red");
				}

				provisionalPriceTable.setCaption("Provisional Price");
				provisionalPriceTable.setWidth("90%");
				BeanItemContainer provisionalPriceContainer = new BeanItemContainer<ContractResourcePrice>(
						ContractResourcePrice.class);
				provisionalPriceTable.setContainerDataSource(provisionalPriceContainer);

				Item provisionalPriceType = new Item();
				provisionalPriceType.setId(ItemConstants.ITEM_PROVISIONAL_PRICE);
				provisionalPriceContainer.addAll(contractresourcePriceService
						.findByContractResourceAndPriceType(resourceItem, provisionalPriceType));

				provisionalPriceTable.setPageLength(provisionalPriceTable.getItemIds().size());

				provisionalPriceTable.setColumnHeader("componentName", "Component Name");
				provisionalPriceTable.setColumnHeader("componentDetail", "Detail");
				provisionalPriceTable.setColumnHeader("uom", "UOM");
				provisionalPriceTable.setColumnHeader("precision", "Precision");
				provisionalPriceTable.setColumnHeader("action", "Action");

				provisionalPriceTable.addGeneratedColumn("uom", new ColumnGenerator() {
					@Override
					public Object generateCell(final Table source, final Object itemId, Object columnId) {
						ContractResourcePrice elementData = (ContractResourcePrice) itemId;
						if (elementData.getUomType() == null)
							return new Label();
						else
							return new Label(elementData.getUomType().getName());
					}
				});

				provisionalPriceTable.addGeneratedColumn("action", new ColumnGenerator() {
					@Override
					public Object generateCell(final Table source, final Object itemId, Object columnId) {

						ContractResourcePrice elementData = (ContractResourcePrice) itemId;

						HorizontalLayout operationLayout = new HorizontalLayout();
						Button editBtn = new Button("Edit");
						editBtn.setStyleName("link");
						// amend状态下 价格不允许直接修改
						if ((contract.getStatusId().getId() != ItemConstants.CONTRACT_STATUS_ContractAmend
								&& contract.getStatusId().getId() != ItemConstants.CONTRACT_STATUS_ContractAmendReject)) {
							operationLayout.addComponents(editBtn);
						}
						editBtn.addClickListener(e -> {
							// confirm状态求privisional price可以修改 BE-493
							AmendPriceComponentWindow editPriceComponentWindow = new AmendPriceComponentWindow(context);
							elementData.setResourcePriceQps(
									resourcePriceQPService.findByContractResourcePrice(elementData));
							editPriceComponentWindow.initValue(elementData, resourceItem);
							editPriceComponentWindow.setWidth("1500px");
							UI.getCurrent().addWindow(editPriceComponentWindow);
						});

						Button viewButton = new Button("View");
						viewButton.addClickListener(e -> {
							ViewPriceComponentWindow editPriceComponentWindow = new ViewPriceComponentWindow(context);
							List<ResourcePriceQp> qps = resourcePriceQPService.findByContractResourcePrice(elementData);
							elementData.setResourcePriceQps(qps);
							editPriceComponentWindow.initValue(elementData);
							editPriceComponentWindow.setWidth("1500px");
							UI.getCurrent().addWindow(editPriceComponentWindow);
						});

						viewButton.setStyleName("link");
						operationLayout.addComponents(viewButton);

						return operationLayout;
					}
				});
				provisionalPriceTable.setVisibleColumns("componentName", "componentDetail", "uom", "precision",
						"action");

				commodityLayout.addComponents(provisionalPriceTable);

				// 增加amend以后的数据
				if ((contract.getStatusId().getId() == ItemConstants.CONTRACT_STATUS_ContractAmend
						|| contract.getStatusId().getId() == ItemConstants.CONTRACT_STATUS_ContractAmendReject)
						&& amendResource != null && amendProvisionalPriceList != null
						&& amendProvisionalPriceList.size() > 0) {
					Table amendProvisionalPriceTable = new Table();
					amendProvisionalPriceTable.addStyleName("erp-table erp-table-striped");
					amendProvisionalPriceTable.setCaption("Provisional Price");
					amendProvisionalPriceTable.setWidth("90%");
					BeanItemContainer<ContractResourcePriceAmend> amendProvisionalPriceContainer = new BeanItemContainer<ContractResourcePriceAmend>(
							ContractResourcePriceAmend.class);
					amendProvisionalPriceTable.setContainerDataSource(amendProvisionalPriceContainer);

					Item amendProvisionalPriceType = new Item();
					amendProvisionalPriceType.setId(ItemConstants.ITEM_PROVISIONAL_PRICE);

					// 在amend状态下 增加显示新的价格信息
					amendProvisionalPriceContainer.addAll(amendProvisionalPriceList);

					amendProvisionalPriceTable.setPageLength(amendProvisionalPriceTable.getItemIds().size());

					amendProvisionalPriceTable.setColumnHeader("componentName", "Component Name");
					amendProvisionalPriceTable.setColumnHeader("componentDetail", "Detail");
					amendProvisionalPriceTable.setColumnHeader("uom", "UOM");
					amendProvisionalPriceTable.setColumnHeader("precision", "Precision");
					amendProvisionalPriceTable.setColumnHeader("action", "Action");

					amendProvisionalPriceTable.addGeneratedColumn("uom", new ColumnGenerator() {
						@Override
						public Object generateCell(final Table source, final Object itemId, Object columnId) {
							ContractResourcePriceAmend elementData = (ContractResourcePriceAmend) itemId;
							if (elementData.getUomType() == null)
								return new Label();
							else
								return new Label(elementData.getUomType().getName());
						}
					});

					amendProvisionalPriceTable.addGeneratedColumn("action", new ColumnGenerator() {
						@Override
						public Object generateCell(final Table source, final Object itemId, Object columnId) {

							ContractResourcePriceAmend elementData = (ContractResourcePriceAmend) itemId;
							ContractResourcePrice element = new ContractResourcePrice();
							BeanUtils.copyProperties(elementData, element);
							HorizontalLayout operationLayout = new HorizontalLayout();
							Button editButton = new Button("View");
							editButton.addClickListener(e -> {
								ViewPriceComponentWindow editPriceComponentWindow = new ViewPriceComponentWindow(
										context);
								List<ResourcePriceQpAmend> amendQps = resourcePriceQpAmendService
										.findByPriceId(elementData.getId());
								List<ResourcePriceQp> qps = new ArrayList<ResourcePriceQp>();
								for (ResourcePriceQpAmend amendQp : amendQps) {
									ResourcePriceQp qp = new ResourcePriceQp();
									BeanUtils.copyProperties(amendQp, qp);
									qps.add(qp);
								}
								element.setResourcePriceQps(qps);
								editPriceComponentWindow.initValue(element);
								editPriceComponentWindow.setWidth("1500");
								UI.getCurrent().addWindow(editPriceComponentWindow);
							});

							editButton.setStyleName("link");
							operationLayout.addComponents(editButton);

							return operationLayout;
						}
					});
					amendProvisionalPriceTable.setVisibleColumns("componentName", "componentDetail", "uom", "precision",
							"action");

					commodityLayout.addComponents(amendProvisionalPriceTable);

				}

				Table finalPriceTable = new Table();
				finalPriceTable.addStyleName("erp-table erp-table-striped");
				if ((contract.getStatusId().getId() == ItemConstants.CONTRACT_STATUS_ContractAmend
						|| contract.getStatusId().getId() == ItemConstants.CONTRACT_STATUS_ContractAmendReject)
						&& amendResource != null && amendFinalPriceList != null && amendFinalPriceList.size() > 0) {
					finalPriceTable.addStyleName("erp-table erp-table-striped erp-table-border-red");
				}
				finalPriceTable.setCaption("Final Price");
				finalPriceTable.setWidth("90%");
				BeanItemContainer finalPriceContainer = new BeanItemContainer<ContractResourcePrice>(
						ContractResourcePrice.class);
				finalPriceTable.setContainerDataSource(finalPriceContainer);
				finalPriceTable.setColumnHeader("componentName", "Component Name");
				finalPriceTable.setColumnHeader("componentDetail", "Detail");
				finalPriceTable.setColumnHeader("uom", "UOM");
				finalPriceTable.setColumnHeader("precision", "Precision");
				finalPriceTable.setColumnHeader("action", "Action");

				Item finalPriceType = new Item();
				finalPriceType.setId(ItemConstants.ITEM_FINAL_PRICE);
				finalPriceContainer.addAll(
						contractresourcePriceService.findByContractResourceAndPriceType(resourceItem, finalPriceType));
				finalPriceTable.setPageLength(finalPriceTable.getItemIds().size());

				finalPriceTable.addGeneratedColumn("uom", new ColumnGenerator() {
					@Override
					public Object generateCell(final Table source, final Object itemId, Object columnId) {
						ContractResourcePrice elementData = (ContractResourcePrice) itemId;
						if (elementData.getUomType() != null)
							return new Label(elementData.getUomType().getName());
						else
							return new Label();
					}
				});

				finalPriceTable.addGeneratedColumn("action", new ColumnGenerator() {
					@Override
					public Object generateCell(final Table source, final Object itemId, Object columnId) {
						ContractResourcePrice elementData = (ContractResourcePrice) itemId;
						HorizontalLayout operationLayout = new HorizontalLayout();

						Button editBtn = new Button("Edit");
						editBtn.setStyleName("link");
						operationLayout.addComponents(editBtn);
						editBtn.addClickListener(e -> {
							// confirm状态求privisional price可以修改 BE-493
							AmendPriceComponentWindow editPriceComponentWindow = new AmendPriceComponentWindow(context);
							editPriceComponentWindow.initValue(elementData, resourceItem);
							editPriceComponentWindow.setWidth("1500px");
							UI.getCurrent().addWindow(editPriceComponentWindow);
						});

						Button editButton = new Button("View");
						editButton.addClickListener(e -> {
							ViewPriceComponentWindow editPriceComponentWindow = new ViewPriceComponentWindow(context);

							List<ResourcePriceQp> qps = resourcePriceQPService.findByContractResourcePrice(elementData);
							elementData.setResourcePriceQps(qps);

							// List<ResourcePriceQpAmend> amendpriceQpList =
							// resourcePriceQpAmendService.findByPriceId(elementData.getId());
							// List<ResourcePriceQp> resourcePriceQps = new
							// ArrayList<ResourcePriceQp>();
							// for (ResourcePriceQpAmend
							// priceQpAmend:amendpriceQpList){
							// ResourcePriceQp priceQp = new ResourcePriceQp();
							// BeanUtils.copyProperties(priceQpAmend, priceQp);
							// resourcePriceQps.add(priceQp);
							// }
							// elementData.setResourcePriceQps(resourcePriceQps
							// );

							editPriceComponentWindow.initValue(elementData);
							editPriceComponentWindow.setWidth("1500");
							UI.getCurrent().addWindow(editPriceComponentWindow);
						});

						editButton.setStyleName("link");
						operationLayout.addComponents(editButton);

						return operationLayout;
					}
				});
				finalPriceTable.setVisibleColumns("componentName", "componentDetail", "uom", "precision", "action");

				commodityLayout.addComponents(finalPriceTable);
				
				if ((contract.getStatusId().getId() == ItemConstants.CONTRACT_STATUS_ContractAmend
				|| contract.getStatusId().getId() == ItemConstants.CONTRACT_STATUS_ContractAmendReject)
						&& amendResource != null && amendFinalPriceList != null && amendFinalPriceList.size() > 0) {

					// amend以后的数据展示
					Table amendFinalPriceTable = new Table();
					amendFinalPriceTable.addStyleName("erp-table erp-table-striped");
					amendFinalPriceTable.setCaption("Final Price");
					amendFinalPriceTable.setWidth("90%");
					BeanItemContainer<ContractResourcePriceAmend> amendFinalPriceContainer = new BeanItemContainer<ContractResourcePriceAmend>(
							ContractResourcePriceAmend.class);
					amendFinalPriceTable.setContainerDataSource(amendFinalPriceContainer);
					amendFinalPriceTable.setColumnHeader("componentName", "Component Name");
					amendFinalPriceTable.setColumnHeader("componentDetail", "Detail");
					amendFinalPriceTable.setColumnHeader("uom", "UOM");
					amendFinalPriceTable.setColumnHeader("precision", "Precision");
					amendFinalPriceTable.setColumnHeader("action", "Action");

					amendFinalPriceContainer.addAll(amendFinalPriceList);

					Item amendFinalPriceType = new Item();
					amendFinalPriceType.setId(ItemConstants.ITEM_FINAL_PRICE);
					amendFinalPriceTable.setPageLength(amendFinalPriceTable.getItemIds().size());

					amendFinalPriceTable.addGeneratedColumn("uom", new ColumnGenerator() {
						@Override
						public Object generateCell(final Table source, final Object itemId, Object columnId) {
							ContractResourcePriceAmend elementData = (ContractResourcePriceAmend) itemId;
							if (elementData.getUomType() != null)
								return new Label(elementData.getUomType().getName());
							else
								return new Label();
						}
					});

					amendFinalPriceTable.addGeneratedColumn("action", new ColumnGenerator() {
						@Override
						public Object generateCell(final Table source, final Object itemId, Object columnId) {
							ContractResourcePriceAmend amendElementData = (ContractResourcePriceAmend) itemId;
							ContractResourcePrice elementData = new ContractResourcePrice();
							BeanUtils.copyProperties(amendElementData, elementData);

							HorizontalLayout operationLayout = new HorizontalLayout();
							Button editButton = new Button("View");
							editButton.addClickListener(e -> {
								ViewPriceComponentWindow editPriceComponentWindow = new ViewPriceComponentWindow(
										context);
								List<ResourcePriceQpAmend> amendpriceQpList = resourcePriceQpAmendService
										.findByPriceId(elementData.getId());

								List<ResourcePriceQp> resourcePriceQps = new ArrayList<ResourcePriceQp>();
								for (ResourcePriceQpAmend priceQpAmend : amendpriceQpList) {
									ResourcePriceQp priceQp = new ResourcePriceQp();
									BeanUtils.copyProperties(priceQpAmend, priceQp);
									resourcePriceQps.add(priceQp);
								}

								elementData.setResourcePriceQps(resourcePriceQps);
								editPriceComponentWindow.initValue(elementData);
								editPriceComponentWindow.setWidth("1500");
								UI.getCurrent().addWindow(editPriceComponentWindow);
							});

							editButton.setStyleName("link");
							operationLayout.addComponents(editButton);

							return operationLayout;
						}
					});
					amendFinalPriceTable.setVisibleColumns("componentName", "componentDetail", "uom", "precision",
							"action");

					commodityLayout.addComponents(amendFinalPriceTable);
				}

				// 草稿状态的 合同/意向 下的资源增加 clone按钮、(草稿状态下clone按钮出现、其余状态下不出现)
				if (contract.getStatusId().getId() == ItemConstants.CONTRACT_STATUS_ContractDraft
						|| contract.getStatusId().getId() == ItemConstants.CONTRACT_STATUS_ContractRejected
						|| contract.getStatusId().getId() == ItemConstants.CONTRACT_STATUS_ContractAmend
						|| contract.getStatusId().getId() == ItemConstants.CONTRACT_STATUS_ContractAmendReject
						) {
					Button btnClone = new Button("Clone");
					commodityInfoPanel.addHeaderComponents(btnClone);
					btnClone.addStyleName("erp-btn erp-primary");
					// Clone按钮的点击事件、
					btnClone.addClickListener(e -> {
						UI.getCurrent().addWindow(buildSaveMessageBox(resourceItem));
					});
				}

				Button commEdit = new Button("Edit");
				commEdit.addStyleName("erp-btn erp-primary");
				// commoperation.addComponent(commEdit);
				// commoperation.setComponentAlignment(commEdit,
				// Alignment.MIDDLE_LEFT);
				commodityInfoPanel.addHeaderComponents(commEdit);
				// 子项的编辑按钮

				commEdit.addClickListener(e -> {
					addShipPartyWindow = new AddCommodityWindow(context);
					addShipPartyWindow.setWidth("1000");

					addShipPartyWindow.initData(resourceItem);
					addShipPartyWindow.addCloseListener(new CloseListener() {

						@Override
						public void windowClose(CloseEvent e) {
							addShipPartyWindow.clearList();

						}
					});

					UI.getCurrent().addWindow(addShipPartyWindow);
				});

				Button commDel = new Button("Delete");
				commDel.addStyleName("erp-btn erp-secondary");
				// commoperation.addComponent(commDel);
				// commoperation.setComponentAlignment(commDel,
				// Alignment.MIDDLE_LEFT);
				commodityInfoPanel.addHeaderComponents(commDel);
				commDel.addClickListener(e -> {
					UI.getCurrent().addWindow(buildDeleteMessageBox(resourceItem));
				});

				if (contract.getStatusId().getId() == ItemConstants.CONTRACT_STATUS_ContractDraft
						|| contract.getStatusId().getId() == ItemConstants.CONTRACT_STATUS_ContractRejected
						|| contract.getStatusId().getId() == ItemConstants.CONTRACT_STATUS_ContractAmend
						|| contract.getStatusId().getId() == ItemConstants.CONTRACT_STATUS_ContractAmendReject
						) {
					commEdit.setVisible(true);
					commDel.setVisible(true);
				} else {
					commEdit.setVisible(false);
					commDel.setVisible(false);
				}

				i++;
			}
		}

	}

	// 刷新附件表格
	private List<Item> updateTable() {
		List<Item> typeList = new ArrayList<Item>();
		List<Item> list = itemService.findByGroup(ItemConstants.GROUP_ATTACHMENT_TYPE);
		for (Item item : list) {
			if (item.getId() == ItemConstants.ITWM_ATTACHMENT_Contract_Draft
					|| item.getId() == ItemConstants.ITWM_ATTACHMENT_Signed_Contract
					|| item.getId() == ItemConstants.ITEM_COST_DRAFT) {
				typeList.add(item);
			}
		}
		return typeList;
	}

	// zcx 克隆资源
	private void cloneResource(Contractresource resourceItem) {
		// 查询出当前资源
		Contractresource contractresource = (Contractresource) contractresourceService.findById(resourceItem.getId());
		contractresource.setId(null);
		// 生成资源编号
		String contractResourceCode = contractresourceService.findResourceRef(contract, resourceItem.getCommodity());
		contractresource.setResourceRef(contractResourceCode);
		// 克隆商品资源信息、
		contractresourceService.save(contractresource);

		// 克隆首款价、尾款价、
		List<ContractResourcePrice> contractResourcePriceList = contractresourcePriceService
				.findByContractRresource(resourceItem);
		for (ContractResourcePrice contractResourcePrice : contractResourcePriceList) {
			// 需要先查詢 ResourcePriceQp
			List<ResourcePriceQp> resourcePriceQpList = resourcePriceQPService
					.findByContractResourcePrice(contractResourcePrice);

			contractResourcePrice.setId(null);
			contractResourcePrice.setContractResource(contractresource);
			contractresourcePriceService.save(contractResourcePrice);

			// 克隆priceQP、
			for (ResourcePriceQp resourcePriceQp : resourcePriceQpList) {
				resourcePriceQp.setId(null);
				resourcePriceQp.setContractResourcePrice(contractResourcePrice);
				resourcePriceQPService.save(resourcePriceQp);
			}

		}
		// 克隆后刷新页面
		refreshCommodity();
	}

	public MessageBox buildSaveMessageBox(Contractresource resourceItem) {
		// 消息提示框
		MessageBox box = new MessageBox();
		box.setBtnConfirmIcon();
		box.setInfo("Are you sure you want to clone the current resource？");
		box.setYesBtnEvent(e -> {
			cloneResource(resourceItem);
			box.close();
			NotificationUtil.success("Cloning success!");
		});
		box.setNoBtnEvent(e -> {
			box.close();
		});
		return box;
	}

	public void refreshCommodity() {
		List<Contractresource> resourceList = contractresourceService.findByContract(contract);
		commodityLayout.removeAllComponents();
		if (resourceList.size() > 0) {
			int i = 1;
			for (Contractresource resourceItem : resourceList) {
				SimpleDateFormat sdfhms = new SimpleDateFormat("yyyy-MM-dd");

				// 自定义容器
				ERPPanel commodityInfoPanel = new ERPPanel();
				// commodityInfoPanel.addStyleName("erp-mr-10");
				commodityInfoPanel.setCaption("Commodity Description");

				if (contract.getRoleId() != null && contract.getRoleId().getId() != null
						&& contract.getRoleId().getId().intValue() == ItemConstants.ITEM_ROLE_SELLER) {
					StringBuffer sb = new StringBuffer();
					sb.append("Batch").append(i).append(":").append(resourceItem.getResourceRef())
							.append(" ResourceID: <").append(resourceItem.getCounterpartyResource() == null ? ""
									: resourceItem.getCounterpartyResource().getResourceRef())
							.append(">");

					commodityInfoPanel.setHeader(sb.toString());
				} else
					commodityInfoPanel.setHeader("Resource" + i + ": " + resourceItem.getResourceRef());
				commodityLayout.addComponent(commodityInfoPanel);

				// gridview
				GridLayout commodityInfo = new GridLayout(4, 20);
				commodityInfo.addStyleName("erp-form-view");
				commodityInfo.setWidth("100%");
				// commodityInfo.setSpacing(true);
				commodityInfoPanel.addBodyContent(commodityInfo);

				// ************* Line 1 *****************
				Label Commodity = new Label(StringConstants.COMMODITY + ":");
				Commodity.addStyleName("erp-control-label");
				Label CommodityValue = new Label(
						resourceItem.getCommodity() == null ? "" : resourceItem.getCommodity().getGroup().getName());
				CommodityValue.addStyleName("erp-form-control");

				Label Brand = new Label(StringConstants.Brand + ":");
				Brand.addStyleName("erp-control-label");
				Label BrandValue = new Label(
						resourceItem.getCommodity() == null ? "" : resourceItem.getCommodity().getName());
				BrandValue.addStyleName("erp-form-control");

				// ************* Line 2 *****************
				Label Quantity = new Label(StringConstants.QUANTITY + ":");
				Quantity.addStyleName("erp-control-label");
				Label QuantityValue = new Label(NumberUtils.doubleToString(new Double(resourceItem.getQuantity())));
				QuantityValue.addStyleName("erp-form-control");
				Label Tolerance = new Label("+" + resourceItem.getTolerancePlus() == null ? "0"
						: NumberUtils.doubleToString(new Double(resourceItem.getTolerancePlus())) + "%/-"
								+ resourceItem.getToleranceMinus() == null ? "0"
										: NumberUtils.doubleToString(new Double(resourceItem.getToleranceMinus()))
												+ "%");
				Tolerance.addStyleName("erp-form-control");

				// ************* Line 3 *****************
				Label unitform = new Label(StringConstants.Unit + ":");
				unitform.addStyleName("erp-control-label");
				Label unit = new Label(resourceItem.getUint() == null ? "" : resourceItem.getUint().getName());
				unit.addStyleName("erp-form-control");

				Label currency = new Label(StringConstants.Currency + ":");
				currency.addStyleName("erp-control-label");
				Label cuurencyValue = new Label(
						resourceItem.getCurrency() == null ? "" : resourceItem.getCurrency().getName());
				cuurencyValue.addStyleName("erp-form-control");

				// ************* Line 4 *****************

				Label priceshortform = new Label(StringConstants.Price_Short_Form + ":");
				priceshortform.addStyleName("erp-control-label");
				Label priceshortformValue = new Label(resourceItem.getPriceDetail());
				priceshortformValue.addStyleName("erp-form-control");

				// ************* Line 5 *****************
				Label priceformula = new Label(StringConstants.Price_Details + ":");
				priceformula.addStyleName("erp-control-label");
				Label priceformulaValue = new Label(resourceItem.getPriceFormula());
				priceformulaValue.addStyleName("erp-form-control");

				// ************* Line 6 *****************
				// Laycan Start Date
				Label laycanStartDateLabel = new Label(StringConstants.Laycan_Start_Date + ":");
				laycanStartDateLabel.addStyleName("erp-control-label");

				Label laycanStartDateValue;
				if (resourceItem.getLaycanStartDate() != null)
					laycanStartDateValue = new Label(sdfhms.format(resourceItem.getLaycanStartDate()));
				else
					laycanStartDateValue = new Label();
				laycanStartDateValue.addStyleName("erp-form-control");

				// Laycan End Date
				Label laycanEndDateLabel = new Label(StringConstants.Laycan_End_Date + ":");
				laycanEndDateLabel.addStyleName("erp-control-label");
				Label laycanEndDateValue;
				if (resourceItem.getLaycanEndDate() != null)
					laycanEndDateValue = new Label(sdfhms.format(resourceItem.getLaycanEndDate()));
				else
					laycanEndDateValue = new Label();
				laycanEndDateValue.addStyleName("erp-form-control");

				// ************* Line 7 *****************
				// Load Port
				Label loadPortLabel = new Label(StringConstants.Load_Port + ":");
				loadPortLabel.addStyleName("erp-control-label");
				Label loadPortValue = new Label(
						resourceItem.getLoadPort() == null ? "" : resourceItem.getLoadPort().getName());
				loadPortValue.addStyleName("erp-form-control");

				// Discharging Port
				Label dischargingPortLabel = new Label(StringConstants.Discharging_Port + ":");
				dischargingPortLabel.addStyleName("erp-control-label");
				Label dischargingPortValue = new Label(
						resourceItem.getDischargingPort() == null ? "" : resourceItem.getDischargingPort().getName());
				dischargingPortValue.addStyleName("erp-form-control");

				// ************* Line 8 *****************
				// Incoterms
				Label incotermsLabel = new Label(StringConstants.Incoterms + ":");
				incotermsLabel.addStyleName("erp-control-label");
				Label incotermsValue = new Label(
						resourceItem.getIncoterms() == null ? "" : resourceItem.getIncoterms().getName());
				incotermsValue.addStyleName("erp-form-control");
				incotermsValue.setWidth("100%");

				// Settlement
				Label settlementLabel = new Label(StringConstants.Weight_Settlement + ":");
				settlementLabel.addStyleName("erp-control-label");
				Label settlementValue = new Label(
						resourceItem.getSettlement() == null ? "" : resourceItem.getSettlement().getName());
				settlementValue.addStyleName("erp-form-control");
				settlementValue.setWidth("100%");

				Label priceUintLabel = new Label(StringConstants.Unit_Settlement + ":");
				priceUintLabel.addStyleName("erp-control-label");
				Label priceUintValue = new Label(
						resourceItem.getPriceUint() == null ? "" : resourceItem.getPriceUint().getName());
				priceUintValue.addStyleName("erp-form-control");
				priceUintValue.setWidth("100%");

				Label feSettlementLabel = new Label(StringConstants.Fe_Settlement + ":");
				feSettlementLabel.addStyleName("erp-control-label");
				Label feSettlementValue = new Label(
						resourceItem.getFeSettlement() == null ? "" : resourceItem.getFeSettlement().getName());
				feSettlementValue.addStyleName("erp-form-control");
				feSettlementValue.setWidth("100%");

				Label chemicalSettlementLabel = new Label(StringConstants.Chemical_Settlement + ":");
				chemicalSettlementLabel.addStyleName("erp-control-label");
				Label chemicalSettlementValue = new Label(resourceItem.getChemicalSettlement() == null ? ""
						: resourceItem.getChemicalSettlement().getName());
				chemicalSettlementValue.addStyleName("erp-form-control");
				chemicalSettlementValue.setWidth("100%");

				// ************* Line 10 *****************
				// Floor Price Applicable:
				Label isFloorPriceLabel = new Label(StringConstants.Floor_Price_Applicable + ":");
				isFloorPriceLabel.addStyleName("erp-control-label");
				CheckBox isFloorPriceValue = new CheckBox();
				isFloorPriceValue.setEnabled(false);
				isFloorPriceValue.addStyleName("erp-checkbox");
				isFloorPriceValue.setWidth("100%");
				isFloorPriceValue
						.setValue(resourceItem.getIsFloorPrice() == null ? false : resourceItem.getIsFloorPrice());

				// ************* Line 11 *****************
				// Floor Price Details
				Label floorPriceDetailsLabel = new Label(StringConstants.Floor_Price_Details + ":");
				floorPriceDetailsLabel.addStyleName("erp-control-label");
				Label floorPriceDetailsValue = new Label(
						resourceItem.getFloorPriceDetails() == null ? "" : resourceItem.getFloorPriceDetails());
				floorPriceDetailsValue.addStyleName("erp-form-control");
				floorPriceDetailsValue.setWidth("100%");

				// ************* Line 12 *****************
				// Notes
				Label memoLabel = new Label(StringConstants.Notes + ":");
				memoLabel.addStyleName("erp-control-label");
				Label memoValue = new Label(resourceItem.getMemo() == null ? "" : resourceItem.getMemo());
				memoValue.addStyleName("erp-form-control");
				memoValue.setWidth("100%");

				// Turntime
				Label turntimeLabel = new Label(StringConstants.Turntime + ":");
				turntimeLabel.addStyleName("erp-control-label");
				Label turntimeValue = new Label(resourceItem.getTurntime() == null ? "" : resourceItem.getTurntime());
				turntimeLabel.addStyleName("erp-form-control");

				// Demurrage Rate
				Label demurrageRateLabel = new Label(StringConstants.Demurrage_Rate + ":");
				demurrageRateLabel.addStyleName("erp-control-label");
				Label demurrageRateValue = new Label(
						resourceItem.getDemurrageRate() == null ? "" : resourceItem.getDemurrageRate().toString());
				demurrageRateLabel.addStyleName("erp-form-control");

				// Latest shipment Date
				Label latestShipmentDateLabel = new Label(StringConstants.Latest_shipment_Date + ":");
				latestShipmentDateLabel.addStyleName("erp-control-label");
				Label latestShipmentDateValue;
				if (resourceItem.getLatestShipmentDate() != null)
					latestShipmentDateValue = new Label(sdfhms.format(resourceItem.getLatestShipmentDate()));
				else
					latestShipmentDateValue = new Label();
				latestShipmentDateValue.addStyleName("erp-form-control");

				// Latest Arrival Date
				Label latestArrivalPeriodDateLabel = new Label(StringConstants.Latest_Arrival_Date + ":");
				latestArrivalPeriodDateLabel.addStyleName("erp-control-label");
				Label latestArrivalPeriodDateValue;
				if (resourceItem.getLatestArrivalPeriodDate() != null)
					latestArrivalPeriodDateValue = new Label(sdfhms.format(resourceItem.getLatestArrivalPeriodDate()));
				else
					latestArrivalPeriodDateValue = new Label();
				latestArrivalPeriodDateValue.addStyleName("erp-form-control");

				// latestLcDateDesc
				Label latestLcDateDescLabel = new Label(StringConstants.LATEST_LC_DATE_DESC + ":");
				latestLcDateDescLabel.addStyleName("erp-control-label");
				Label latestLcDateDescValue = new Label(
						resourceItem.getLatestLcDateDesc() == null ? "" : resourceItem.getLatestLcDateDesc());
				latestLcDateDescValue.addStyleName("erp-form-control");

				// latestCiqDateDesc
				Label latestCiqDateDescLabel = new Label(StringConstants.LATEST_CIQ_DATE_DESC + ":");
				latestCiqDateDescLabel.addStyleName("erp-control-label");
				Label latestCiqDateDescValue = new Label(
						resourceItem.getLatestCiqDateDesc() == null ? "" : resourceItem.getLatestCiqDateDesc());
				latestCiqDateDescValue.addStyleName("erp-form-control");

				// preInsurance
				Label preInsuranceLabel = new Label(StringConstants.PRE_INSURANCE + ":");
				preInsuranceLabel.addStyleName("erp-control-label");

				Label preInsuranceGroupValue = new Label();
				preInsuranceGroupValue.addStyleName("erp-form-control");
				if (resourceItem.getPreInsurance() != null && !resourceItem.getPreInsurance().equals("")) {
					if (resourceItem.getPreInsurance().equals("Yes")) {
						preInsuranceGroupValue.setValue("Yes");
					} else if (resourceItem.getPreInsurance().equals("No")) {
						preInsuranceGroupValue.setValue("No");
					}
				}

				commodityInfo.addComponent(Commodity, 0, 0);
				commodityInfo.addComponent(CommodityValue, 1, 0);
				commodityInfo.addComponent(Brand, 2, 0);
				commodityInfo.addComponent(BrandValue, 3, 0);
				commodityInfo.addComponent(Quantity, 0, 1);
				commodityInfo.addComponent(QuantityValue, 1, 1);
				commodityInfo.addComponent(Tolerance, 2, 1, 3, 1);
				commodityInfo.addComponent(unitform, 0, 2);
				commodityInfo.addComponent(unit, 1, 2);
				commodityInfo.addComponent(currency, 2, 2);
				commodityInfo.addComponent(cuurencyValue, 3, 2);
				commodityInfo.addComponent(priceshortform, 0, 3);
				commodityInfo.addComponent(priceshortformValue, 1, 3, 3, 3);
				commodityInfo.addComponent(priceformula, 0, 4);
				commodityInfo.addComponent(priceformulaValue, 1, 4, 3, 4);
				commodityInfo.addComponent(laycanStartDateLabel, 0, 5);
				commodityInfo.addComponent(laycanStartDateValue, 1, 5);
				commodityInfo.addComponent(laycanEndDateLabel, 2, 5);
				commodityInfo.addComponent(laycanEndDateValue, 3, 5);
				commodityInfo.addComponent(loadPortLabel, 0, 6);
				commodityInfo.addComponent(loadPortValue, 1, 6);
				commodityInfo.addComponent(latestShipmentDateLabel, 2, 6);
				commodityInfo.addComponent(latestShipmentDateValue, 3, 6);
				// commodityInfo.addComponent(loadStartDateValueLabel, 0, 9);
				// commodityInfo.addComponent(loadStartDateValue, 1, 9);
				// commodityInfo.addComponent(loadEndDateValueLabel, 2, 9);
				// commodityInfo.addComponent(loadEndDateValue, 3, 9);
				commodityInfo.addComponent(dischargingPortLabel, 0, 7);
				commodityInfo.addComponent(dischargingPortValue, 1, 7);
				// commodityInfo.addComponent(dischargeEndDateValueLabel, 2,
				// 10);
				// commodityInfo.addComponent(dischargeEndDateValue, 3, 10);
				commodityInfo.addComponent(latestArrivalPeriodDateLabel, 2, 7);
				commodityInfo.addComponent(latestArrivalPeriodDateValue, 3, 7);
				commodityInfo.addComponent(incotermsLabel, 0, 8);
				commodityInfo.addComponent(incotermsValue, 1, 8);
				commodityInfo.addComponent(settlementLabel, 0, 9);
				commodityInfo.addComponent(settlementValue, 1, 9);
				commodityInfo.addComponent(priceUintLabel, 2, 9);
				commodityInfo.addComponent(priceUintValue, 3, 9);
				commodityInfo.addComponent(feSettlementLabel, 0, 10);
				commodityInfo.addComponent(feSettlementValue, 1, 10);
				commodityInfo.addComponent(chemicalSettlementLabel, 2, 10);
				commodityInfo.addComponent(chemicalSettlementValue, 3, 10);
				commodityInfo.addComponent(isFloorPriceLabel, 0, 11);
				commodityInfo.addComponent(isFloorPriceValue, 1, 11, 3, 11);
				commodityInfo.addComponent(floorPriceDetailsLabel, 0, 12);
				commodityInfo.addComponent(floorPriceDetailsValue, 1, 12, 3, 12);
				commodityInfo.addComponent(memoLabel, 0, 13);
				commodityInfo.addComponent(memoValue, 1, 13, 3, 13);
				commodityInfo.addComponent(turntimeLabel, 0, 14);
				commodityInfo.addComponent(turntimeValue, 1, 14);
				commodityInfo.addComponent(demurrageRateLabel, 2, 14);
				commodityInfo.addComponent(demurrageRateValue, 3, 14);
				/*
				 * commodityInfo.addComponent(latestLcDateLabel, 0, 15);
				 * commodityInfo.addComponent(latestLcDateValue, 1, 15, 3, 15);
				 */
				commodityInfo.addComponent(latestLcDateDescLabel, 0, 15);
				commodityInfo.addComponent(latestLcDateDescValue, 1, 15, 3, 15);
				/*
				 * commodityInfo.addComponent(latestCiqDateLabel, 0, 17);
				 * commodityInfo.addComponent(latestCiqDateValue, 1, 17, 3, 17);
				 */
				commodityInfo.addComponent(latestCiqDateDescLabel, 0, 16);
				commodityInfo.addComponent(latestCiqDateDescValue, 1, 16, 3, 16);
				if (resourceItem.getContract().getRoleId().getId() == 2) {
					commodityInfo.addComponent(preInsuranceLabel, 0, 17);
					commodityInfo.addComponent(preInsuranceGroupValue, 1, 17);
				}
				Table provisionalPriceTable = new Table();
				provisionalPriceTable.addStyleName("erp-table erp-table-striped");
				provisionalPriceTable.setCaption("Provisional Price");
				provisionalPriceTable.setWidth("90%");
				BeanItemContainer provisionalPriceContainer = new BeanItemContainer<ContractResourcePrice>(
						ContractResourcePrice.class);
				provisionalPriceTable.setContainerDataSource(provisionalPriceContainer);

				Item provisionalPriceType = new Item();
				provisionalPriceType.setId(ItemConstants.ITEM_PROVISIONAL_PRICE);
				provisionalPriceContainer.addAll(contractresourcePriceService
						.findByContractResourceAndPriceType(resourceItem, provisionalPriceType));
				provisionalPriceTable.setPageLength(provisionalPriceTable.getItemIds().size());

				provisionalPriceTable.setColumnHeader("componentName", "Component Name");
				provisionalPriceTable.setColumnHeader("componentDetail", "Detail");
				provisionalPriceTable.setColumnHeader("uom", "UOM");
				provisionalPriceTable.setColumnHeader("precision", "Precision");
				provisionalPriceTable.setColumnHeader("action", "Action");

				provisionalPriceTable.addGeneratedColumn("uom", new ColumnGenerator() {
					@Override
					public Object generateCell(final Table source, final Object itemId, Object columnId) {
						ContractResourcePrice elementData = (ContractResourcePrice) itemId;
						return new Label(elementData.getUomType() == null ? "" : elementData.getUomType().getName());
					}
				});

				provisionalPriceTable.addGeneratedColumn("action", new ColumnGenerator() {
					@Override
					public Object generateCell(final Table source, final Object itemId, Object columnId) {
						ContractResourcePrice elementData = (ContractResourcePrice) itemId;
						HorizontalLayout operationLayout = new HorizontalLayout();

						Button editBtn = new Button("Edit");
						editBtn.setStyleName("link");
						operationLayout.addComponents(editBtn);
						editBtn.addClickListener(e -> {
							// confirm状态求privisional price可以修改 BE-493
							AmendPriceComponentWindow editPriceComponentWindow = new AmendPriceComponentWindow(context);
							editPriceComponentWindow.initValue(elementData, resourceItem);
							editPriceComponentWindow.setWidth("1500px");
							UI.getCurrent().addWindow(editPriceComponentWindow);
						});

						Button viewButton = new Button("View");
						viewButton.addClickListener(e -> {
							ViewPriceComponentWindow editPriceComponentWindow = new ViewPriceComponentWindow(context);
							editPriceComponentWindow.initValue(elementData);
							editPriceComponentWindow.setWidth("1500");
							UI.getCurrent().addWindow(editPriceComponentWindow);
						});

						viewButton.setStyleName("link");
						operationLayout.addComponents(viewButton);

						return operationLayout;
					}
				});
				provisionalPriceTable.setVisibleColumns("componentName", "componentDetail", "uom", "precision",
						"action");

				commodityLayout.addComponents(provisionalPriceTable);

				Table finalPriceTable = new Table();
				finalPriceTable.addStyleName("erp-table erp-table-striped");
				finalPriceTable.setCaption("Final Price");
				finalPriceTable.setWidth("90%");
				BeanItemContainer finalPriceContainer = new BeanItemContainer<ContractResourcePrice>(
						ContractResourcePrice.class);
				finalPriceTable.setContainerDataSource(finalPriceContainer);
				finalPriceTable.setColumnHeader("componentName", "Component Name");
				finalPriceTable.setColumnHeader("componentDetail", "Detail");
				finalPriceTable.setColumnHeader("uom", "UOM");
				finalPriceTable.setColumnHeader("precision", "Precision");
				finalPriceTable.setColumnHeader("action", "Action");

				Item finalPriceType = new Item();
				finalPriceType.setId(ItemConstants.ITEM_FINAL_PRICE);
				finalPriceContainer.addAll(
						contractresourcePriceService.findByContractResourceAndPriceType(resourceItem, finalPriceType));
				finalPriceTable.setPageLength(finalPriceTable.getItemIds().size());

				finalPriceTable.addGeneratedColumn("uom", new ColumnGenerator() {
					@Override
					public Object generateCell(final Table source, final Object itemId, Object columnId) {
						ContractResourcePrice elementData = (ContractResourcePrice) itemId;
						return new Label(elementData.getUomType().getName());
					}
				});

				finalPriceTable.addGeneratedColumn("action", new ColumnGenerator() {
					@Override
					public Object generateCell(final Table source, final Object itemId, Object columnId) {
						ContractResourcePrice elementData = (ContractResourcePrice) itemId;
						HorizontalLayout operationLayout = new HorizontalLayout();

						Button editBtn = new Button("Edit");
						editBtn.setStyleName("link");
						operationLayout.addComponents(editBtn);
						editBtn.addClickListener(e -> {
							// confirm状态求privisional price可以修改 BE-493
							AmendPriceComponentWindow editPriceComponentWindow = new AmendPriceComponentWindow(context);
							editPriceComponentWindow.initValue(elementData, resourceItem);
							editPriceComponentWindow.setWidth("1500px");
							UI.getCurrent().addWindow(editPriceComponentWindow);
						});

						Button editButton = new Button("View");
						editButton.addClickListener(e -> {
							ViewPriceComponentWindow editPriceComponentWindow = new ViewPriceComponentWindow(context);
							editPriceComponentWindow.initValue(elementData);
							editPriceComponentWindow.setWidth("1500");
							UI.getCurrent().addWindow(editPriceComponentWindow);
						});

						editButton.setStyleName("link");
						operationLayout.addComponents(editButton);

						return operationLayout;
					}
				});
				finalPriceTable.setVisibleColumns("componentName", "componentDetail", "uom", "precision", "action");

				commodityLayout.addComponents(finalPriceTable);
				// zcx 草稿状态的 合同/意向 下的资源增加 clone按钮、(草稿状态下clone按钮出现、其余状态下不出现)
				if (contract.getStatusId().getId() == ItemConstants.CONTRACT_STATUS_ContractDraft) {
					Button btnClone = new Button("Clone");
					commodityInfoPanel.addHeaderComponents(btnClone);
					btnClone.addStyleName("erp-btn erp-primary");
					// Clone按钮的点击事件、
					btnClone.addClickListener(e -> {
						UI.getCurrent().addWindow(buildSaveMessageBox(resourceItem));
					});
				}
				Button commEdit = new Button("Edit");
				commodityInfoPanel.addHeaderComponents(commEdit);
				commEdit.addStyleName("erp-btn erp-primary");
				commEdit.addClickListener(e -> {
					addShipPartyWindow = new AddCommodityWindow(context);
					addShipPartyWindow.initData(resourceItem);
					addShipPartyWindow.setWidth("1000");
					addShipPartyWindow.addCloseListener(new CloseListener() {

						@Override
						public void windowClose(CloseEvent e) {
							addShipPartyWindow.clearList();

						}
					});
					UI.getCurrent().addWindow(addShipPartyWindow);
				});

				Button commDel = new Button("Delete");
				commodityInfoPanel.addHeaderComponents(commDel);
				commDel.addStyleName("erp-btn erp-secondary");
				commDel.addClickListener(e -> {
					UI.getCurrent().addWindow(buildDeleteMessageBox(resourceItem));
				});
				
				if (contract.getStatusId().getId() == ItemConstants.CONTRACT_STATUS_ContractDraft
						|| contract.getStatusId().getId() == ItemConstants.CONTRACT_STATUS_ContractRejected
						|| contract.getStatusId().getId() == ItemConstants.CONTRACT_STATUS_ContractAmend
						|| contract.getStatusId().getId() == ItemConstants.CONTRACT_STATUS_ContractAmendReject
						) {
					commEdit.setVisible(true);
					commDel.setVisible(true);
				} else {
					commEdit.setVisible(false);
					commDel.setVisible(false);
				}

				i++;
			}

		}
	}

	public MessageBox buildDeleteMessageBox(Contractresource resourceItem) {
		// 消息删除提示框
		MessageBox box = new MessageBox();
		box.setBtnDeleteIcon();
		box.setInfo("Are you sure you want to delete？");
		box.setYesBtnEvent(e -> {
			box.close();
			deleteContractResource(resourceItem);
		});
		box.setNoBtnEvent(e -> {
			box.close();
		});
		return box;
	}

	public void deleteContractResource(Contractresource resourceItem) {

		Double useAmount = contractresourceService.findCounterPartyAmnout(resourceItem.getCounterpartyResource());
		if (useAmount != null) {
			NotificationUtil.show("This Resouce has been allocated, Cannot be delete!");
		} else {
			resourcePriceQPService.deleteByContractresource(resourceItem);
			// 删除resourceComponent之前，先删除resourceComponentPenalty
			List<ResourceComponent> resourceComponentList = resourceComponentService
					.findByContractresource(resourceItem);
			for (ResourceComponent resourceComponent : resourceComponentList) {
				resourceComponentPenaltyService.deleteByResourceComponent(resourceComponent);
			}
			resourceComponentService.deleteByContractresource(resourceItem);
			contractresourcePriceService.deleteByContractResource(resourceItem);
			contractresourceService.delete(resourceItem);
			if (resourceItem.getCounterpartyResource() != null) {
				Double CTuseAmount = contractresourceService
						.findCounterPartyAmnout(resourceItem.getCounterpartyResource());
				if (CTuseAmount != null) {
					resourceItem.getCounterpartyResource()
							.setBalQty(resourceItem.getCounterpartyResource().getQuantity() - CTuseAmount);
				} else {
					resourceItem.getCounterpartyResource()
							.setBalQty(resourceItem.getCounterpartyResource().getQuantity());
				}
				contractresourceService.save(resourceItem.getCounterpartyResource());
			}
		}
	}

	public void deleteContractResourcee(Contractresource resourceItem) {
		resourcePriceQPService.deleteByContractresource(resourceItem);
		resourceComponentService.deleteByContractresource(resourceItem);
		contractresourcePriceService.deleteByContractResource(resourceItem);
		contractresourceService.delete(resourceItem);
		if (resourceItem.getCounterpartyResource() != null) {
			Double CTuseAmount = contractresourceService.findCounterPartyAmnout(resourceItem.getCounterpartyResource());
			if (CTuseAmount != null) {
				resourceItem.getCounterpartyResource()
						.setBalQty(resourceItem.getCounterpartyResource().getQuantity() - CTuseAmount);
			} else {
				resourceItem.getCounterpartyResource().setBalQty(resourceItem.getCounterpartyResource().getQuantity());
			}
			contractresourceService.save(resourceItem.getCounterpartyResource());
		}
		refreshCommodity();
	}

	public Contract getContract() {
		return contract;
	}

	public void setContract(Contract contract) {
		this.contract = contract;
	}

	public AddCommodityWindow getAddShipPartyWindow() {
		return addShipPartyWindow;
	}

	public void setAddShipPartyWindow(AddCommodityWindow addShipPartyWindow) {
		this.addShipPartyWindow = addShipPartyWindow;
	}

	private User getCurrentUser() {
		return (User) VaadinSession.getCurrent().getAttribute(User.class.getName());
	}

	public Boolean checkResource(Contract contract) {
		Boolean cheResource = true;
		List<Contractresource> contractresourceList = contractresourceService.findByContract(contract);
		if (contractresourceList.size() < 1) {
			return cheResource = true;
		} else {

			for (Contractresource contractresource : contractresourceList) {
				if (contractresource.getCommodity() == null) {
					NotificationUtil.error("Commodity of the resource  number " + contractresource.getResourceRef()
							+ " can not be null");
					return cheResource = false;
				}
				if (contractresource.getQuantity() == null || contractresource.getQuantity().equals("")) {
					NotificationUtil.error("Quantity of the resource  number " + contractresource.getResourceRef()
							+ " can not be null");
					return cheResource = false;
				}
				if (contractresource.getUint() == null) {
					NotificationUtil.error(
							"Unit of the resource  number " + contractresource.getResourceRef() + " can not be null");
					return cheResource = false;
				}
				if (contractresource.getCurrency() == null) {
					NotificationUtil.error("Currency of the resource  number " + contractresource.getResourceRef()
							+ " can not be null");
					return cheResource = false;
				}
				if (contractresource.getLoadPort() == null) {
					NotificationUtil.error("Load Port of the resource  number " + contractresource.getResourceRef()
							+ "  can not be null");
					return cheResource = false;
				}
				if (contractresource.getDischargingPort() == null) {
					NotificationUtil.error("Discharging Port  of the resource  number "
							+ contractresource.getResourceRef() + " can not be null");
					return cheResource = false;
				}
				if (contractresource.getSettlement() == null) {

					NotificationUtil.error("Settlement of the resource  number " + contractresource.getResourceRef()
							+ " can not be null");
					return cheResource = false;
				}
				/*
				 * if (contractresource.getDemurrageRate().equals("")) {
				 * NotificationUtil.error(
				 * "DemurrageRate of the resource  number " +
				 * contractresource.getResourceRef() + " can not be null");
				 * return cheResource = false; }
				 */
			}
		}
		return cheResource;

	}

	private String getAmend(String txt, String amendTxt) {
		if (amendTxt != null && !amendTxt.equals("") && !amendTxt.equals(txt)) {
			return "<span class=\"erp-txt-lineth erp-txt-red\">" + txt + "</span>" + amendTxt;
		} else {
			return txt;
		}
	}

	@SuppressWarnings("unchecked")
	public Boolean checkPrice() {
		if (commodityLayout == null || commodityLayout.getComponentCount() == 0) {
			NotificationUtil.error("The Contract has no resources.");
			return false;
		}

		List<ContractResourcePrice> provisionalList = null;
		List<ContractResourcePrice> finalList = null;

		for (int i = 0; i < commodityLayout.getComponentCount();) {
			if (i >= commodityLayout.getComponentCount()) {
				break;
			}

			com.vaadin.ui.Component component = commodityLayout.getComponent(i);

			String resourceRef = "";
			if (component instanceof ERPPanel && component.getCaption().equals("Commodity Description")) {
				ERPPanel commodityInfoPanel = (ERPPanel) component;

				if (commodityInfoPanel.getComponentCount() > 0) {
					VerticalLayout panelStyle = (VerticalLayout) commodityInfoPanel.getComponent(0);
					if (panelStyle.getComponentCount() > 0) {
						CssLayout panelHeader = (CssLayout) panelStyle.getComponent(0);
						if (panelHeader.getComponentCount() > 0) {
							Label phlabel = (Label) panelHeader.getComponent(0);
							resourceRef = phlabel.getValue().toString();
						}
					}
				}

				if (StringUtils.isTrimEmpty(resourceRef))
					resourceRef = "The";
				else {
					resourceRef += "'";
				}
			}

			int j = 1;
			while ((i + j) < commodityLayout.getComponentCount()) {
				component = commodityLayout.getComponent(i + j);

				if (component instanceof ERPPanel && component.getCaption().equals("Commodity Description")) {
					break;
				}

				if (component instanceof Table) {
					if (component.getCaption().equals("Provisional Price")) {
						Table provisionalPriceTable = (Table) component;
						provisionalList = (List<ContractResourcePrice>) provisionalPriceTable.getItemIds();
					}

					if (component.getCaption().equals("Final Price")) {
						Table finalPriceTable = (Table) component;
						finalList = (List<ContractResourcePrice>) finalPriceTable.getItemIds();
					}
				}

				j++;
			}

			i += j;

			if (ObjectUtils.isEmpty(finalList)) {
				NotificationUtil.error("Please fill in " + resourceRef + " Final Price.");
				return false;
			}

			if (!checkPriceDetail(finalList)) {
				NotificationUtil.error(resourceRef + " Final Price is not complete, please fill in the complete.");
				return false;
			}
		}

		return true;
	}

	private boolean checkPriceDetail(List<ContractResourcePrice> priceList) {
		if (ObjectUtils.isEmpty(priceList)) {
			return false;
		}

		for (ContractResourcePrice price : priceList) {
			List<ResourcePriceQp> priceQpList = price.getResourcePriceQps();

			if (StringUtils.isTrimEmpty(price.getComponentDetail()))
				return false;

			// 判断是否含有PriceIndex
			boolean hasNo = hasNoPriceIndex(price.getComponentDetail());
			if (ObjectUtils.isEmpty(priceQpList) && !hasNo)
				return false;

			for (ResourcePriceQp qp : priceQpList) {
				if (qp.getPrecisionValue().intValue() <= 0)
					return false;

				if (qp.getPeriodTypeId() == null)
					return false;
			}
		}

		return true;
	}

	private boolean hasNoPriceIndex(String componentDetail) {
		StringTokenizer st = new StringTokenizer(componentDetail, "(,)+-*/");
		while (st.hasMoreElements()) {
			String element = st.nextToken().trim();
			if (!element.equals("Round") && !element.equals("Max")) {
				Pattern pattern = Pattern.compile("^(-?\\d+)(\\.\\d+)?");
				if (!pattern.matcher(element).matches()) {
					PriceIndex component = priceComponentService.findByComponentCode(element);
					if (component != null && component.getComponentType().getId() == ItemConstants.ITEM_Market_Index) {
						return false;
					}
				}
			}
		}
		return true;
	}

}
