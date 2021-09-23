package com.bpt.ui.view.physical.Contract.LC;

import java.text.SimpleDateFormat;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.activiti.engine.TaskService;
import org.activiti.engine.task.Task;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Component;

import com.bpt.entity.Contract;
import com.bpt.entity.Letterofcredit;
import com.bpt.service.LCResourceService;
import com.bpt.service.LCService;
import com.bpt.service.LetterofcreditHistoryService;
import com.bpt.ui.component.ConfirmButton;
import com.bpt.ui.component.ERPPanel;
import com.bpt.ui.component.NumberLabel;
import com.bpt.ui.view.finance.LC.EditLCWindow;
import com.bpt.ui.view.finance.LC.search.LCSearch;
import com.bpt.ui.view.physical.Contract.LC.lcamend.LCAmendResubmitWindow;
import com.bpt.ui.view.physical.Contract.LC.lcamend.LCAmendWindow;
import com.bpt.ui.view.physical.Contract.LC.template.ExportApproval;
import com.bpt.util.DownloaderUtil;
import com.bpt.util.StringUtils;
import com.bpt.util.downloader.StreamSourceAsWordTemplate;
import com.constant.ItemConstants;
import com.constant.ItemEnum;
import com.constant.StringConstants;
import com.vaadin.spring.annotation.UIScope;
import com.vaadin.ui.Button;
import com.vaadin.ui.CustomComponent;
import com.vaadin.ui.UI;
import com.vaadin.v7.data.util.BeanItemContainer;
import com.vaadin.v7.ui.HorizontalLayout;
import com.vaadin.v7.ui.Label;
import com.vaadin.v7.ui.Table;
import com.vaadin.v7.ui.Table.ColumnGenerator;
import com.vaadin.v7.ui.VerticalLayout;

@SuppressWarnings("serial")
@Component
@UIScope
public class ContractDetailLCView extends CustomComponent implements LCRefresh {

	private Contract contract;

	private LCResourceService lcResourceService;

	private LCService lcService;
	
	@Autowired
	private LetterofcreditHistoryService lcHistService;
	
	@Autowired
	private TaskService taskService;
	
	private Table table;

	private BeanItemContainer<Letterofcredit> container;

	private AddLCWindow addLCWindow;
	private UpdateLCWindow updateLCWindow;

	private Button newLC;
	private ERPPanel panel;

	public ContractDetailLCView(@Autowired ApplicationContext context) {
		contract = new Contract();
		setSizeFull();
		setCaption(StringConstants.LC);

		lcResourceService = context.getBean(LCResourceService.class);
		lcHistService = context.getBean(LetterofcreditHistoryService.class);
		lcService = context.getBean(LCService.class);
		
		// 涓诲竷灞€
		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.setSizeFull();
		mainLayout.addStyleName("erp-box-block erp-p-15");
		setCompositionRoot(mainLayout);

		// 鑷畾涔夊鍣�
		panel = new ERPPanel();
		panel.setHeader("Contract Reference:");
		mainLayout.addComponent(panel);

		// 鎸夐挳
		newLC = new Button(StringConstants.New_LC);
		newLC.addStyleName("erp-btn erp-primary");
		newLC.addClickListener(e -> {
			addLCWindow = new AddLCWindow(context, ContractDetailLCView.this);
			addLCWindow.initDate(contract);
			addLCWindow.setWidth("1200");
			UI.getCurrent().addWindow(addLCWindow);
		});
		panel.addHeaderComponents(newLC);

		// 琛ㄦ牸
		table = new Table();
		table.addStyleName("erp-table erp-table-striped");
		panel.addBodyContent(table);

		container = new BeanItemContainer<Letterofcredit>(Letterofcredit.class);
		table.setContainerDataSource(container);

		table.setColumnHeader("lcReference", StringConstants.LC_No);
		table.setColumnHeader("lcShortDesc", StringConstants.LC_SHORT_DESC);
		table.setColumnHeader("lcDate", StringConstants.LC_Date);
		table.setColumnHeader("imported", StringConstants.Import_Export);
		table.setColumnHeader("status", StringConstants.STATUS);
		table.setColumnHeader("issuingBank", StringConstants.Issuing_Bank);
		table.setColumnHeader("lcAmount", StringConstants.LC_Amount);
		table.setColumnHeader("currency", StringConstants.LC_Currency);
		table.setColumnHeader("type", StringConstants.LC_Type);
		table.setColumnHeader("expiryDateDesc", StringConstants.Expiry_Date);
		table.setColumnHeader("actualLCExpiryDate", StringConstants.Actual_LC_Expiry_Date);
		table.setColumnHeader("requestor", StringConstants.Request_By);
		table.setColumnHeader("action", StringConstants.ACTION);

		SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
		table.addGeneratedColumn("lcDate", new ColumnGenerator() { // or instead of "Action" you can add ""
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				Letterofcredit elementData = (Letterofcredit) itemId;
				if(elementData.getLcDate()!=null)
					return new Label(sdf.format(elementData.getLcDate()));
				else
					return new Label();

			}
		});
		
		table.addGeneratedColumn("requestor", new ColumnGenerator() { // or instead of "Action" you can add ""
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				Letterofcredit elementData = (Letterofcredit) itemId;
				if(elementData.getCreateBy()!=null)
					return new Label(elementData.getCreateBy().getName());
				else
					return new Label();

			}
		});
		
		table.addGeneratedColumn("status", new ColumnGenerator() { // or instead of "Action" you can add ""
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				Letterofcredit elementData = (Letterofcredit) itemId;
				if(elementData.getStatus()!=null)
					return new Label(elementData.getStatus().getName());
				else
					return new Label();

			}
		});

		table.addGeneratedColumn("lcAmount", new ColumnGenerator() { // or instead of "Action" you can add  ""
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				Letterofcredit elementData = (Letterofcredit) itemId;
				return new NumberLabel(elementData.getLcAmount());

			}
		});

		table.addGeneratedColumn("issuingBank", new ColumnGenerator() { // or instead of "Action" you can add ""
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				Letterofcredit elementData = (Letterofcredit) itemId;
				if (elementData.getIssueBank() != null) {
					return new Label(elementData.getIssueBank().getCompanyCode());
				} else {
					return new Label();
				}

			}
		});

		table.addGeneratedColumn("currency", new ColumnGenerator() { // or instead of "Action" you can add ""
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				Letterofcredit elementData = (Letterofcredit) itemId;
				if (elementData.getLcCurrency() != null) {
					return new Label(elementData.getLcCurrency().getName());
				} else {
					return new Label();
				}

			}
		});

		table.addGeneratedColumn("type", new ColumnGenerator() { // or instead of "Action" you can add ""
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				Letterofcredit elementData = (Letterofcredit) itemId;
				if (elementData.getLcType() != null) {
					return new Label(elementData.getLcType().getName());
				} else {
					return new Label();
				}

			}
		});

		table.addGeneratedColumn("action", new ColumnGenerator() {

			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				Letterofcredit elementData = (Letterofcredit) itemId;

				HorizontalLayout horLayout = new HorizontalLayout();

				Button BrowseBtn = new Button(StringConstants.Browse);
				horLayout.addComponents(BrowseBtn);
				BrowseBtn.addStyleName("link erp-txt-blue");
				BrowseBtn.addClickListener(e -> {
					BrowseLCWindow browseLCWindow = new BrowseLCWindow(context);
					browseLCWindow.initBrowseData(elementData);
					browseLCWindow.setWidth("1200px");
					UI.getCurrent().addWindow(browseLCWindow);
				});
				
				if(contract.getRoleId() != null && contract.getRoleId().getId() == ItemEnum.getInstance().CONTRACT_ROLE_SELLER.getId()) {		
					// 编辑按钮
					Button UpdateBtn = new Button(StringConstants.UPDATE);
					horLayout.addComponents(UpdateBtn);
					UpdateBtn.addStyleName("link");
					UpdateBtn.addClickListener(e -> {
						UpdateLCDateWindow editLCWindow = new UpdateLCDateWindow(context);
						editLCWindow.initEditLCData(elementData);
						editLCWindow.setWidth("1200");
						UI.getCurrent().addWindow(editLCWindow);
					});
				}else {
					Set<Integer> set = new HashSet<>();
					set = new HashSet<>();
					set.add(ItemEnum.getInstance().LC_BANK_APPROVED.getId());
					set.add(ItemEnum.getInstance().LC_BANK_ISSUED.getId());
					set.add(ItemEnum.getInstance().LC_BANK_SUBMITTED.getId());
					
					if(elementData.getStatus()==null || set.contains(elementData.getStatus().getId())){
						Button updateBtn = new Button(StringConstants.UPDATE);
						horLayout.addComponents(updateBtn);
						updateBtn.addStyleName("link erp-txt-blue");
						updateBtn.addClickListener(e -> {
							updateLCWindow = new UpdateLCWindow(context, ContractDetailLCView.this);
							updateLCWindow.initUpdateLCData(elementData, contract);
							updateLCWindow.setWidth("1200");
							UI.getCurrent().addWindow(updateLCWindow);
						});
					}
				}
				
				Set<Integer> set = new HashSet<>();
				set.add(ItemEnum.getInstance().LC_BANK_DRAFT.getId());
				//set.add(ItemEnum.getInstance().LC_BANK_APPROVED.getId());
				set.add(ItemEnum.getInstance().LC_BANK_REJECTED.getId());
				set.add(ItemEnum.getInstance().LC_BANK_REJECT.getId());
				
				if(elementData.getStatus()==null || set.contains(elementData.getStatus().getId())){
					Button EditBtn = new Button(StringConstants.EDIT);
					horLayout.addComponents(EditBtn);
					EditBtn.addStyleName("link erp-txt-blue");
					EditBtn.addClickListener(e -> {
						addLCWindow = new AddLCWindow(context, ContractDetailLCView.this);
						addLCWindow.initEditLCData(elementData, contract);
						addLCWindow.setWidth("1200");
						UI.getCurrent().addWindow(addLCWindow);
					});
				}
				

				
				set = new HashSet<>();
				set.add(ItemEnum.getInstance().LC_BANK_AmendRejected.getId());
				
				if(elementData.getStatus()==null || set.contains(elementData.getStatus().getId())){
					Button amendResubmitBtn = new Button(StringConstants.Amend);
					horLayout.addComponents(amendResubmitBtn);
					amendResubmitBtn.addStyleName("link erp-txt-blue");
					amendResubmitBtn.addClickListener(e -> {
						LCAmendResubmitWindow window = 	context.getBean(LCAmendResubmitWindow.class, ContractDetailLCView.this);
						window.initEditLCData(elementData, contract);
						UI.getCurrent().addWindow(window);
					});
					
					ConfirmButton amendCancelBtn = new ConfirmButton(StringConstants.Amend_Cancel,StringConstants.CONFIRM_CANCEL_AMEND);
					horLayout.addComponents(amendCancelBtn);
					amendCancelBtn.addStyleName("link erp-txt-blue");
					
					amendCancelBtn.addClickListener((e) -> {
						lcHistService.orverRideContract(elementData.getId());
						
						List<Task> taskList = taskService.createTaskQuery().processVariableValueEquals("eventType", "LC")
								.processVariableValueEquals("eventId", new Integer(elementData.getId()).toString()).list();
				
						for (Task task : taskList) {
							Map<String, String> processInsteanceVariables = new HashMap<>();
							processInsteanceVariables.put("RejectedAction", "Cancel");
							taskService.setVariables(task.getId(), processInsteanceVariables);
							taskService.complete(task.getId());
						}
						
						refresh(contract);
					});
				}
				
				if(elementData.getStatus().getId() == ItemConstants.ITEM_Bank_Issued){
					Button amendBtn=new Button(StringConstants.Amend);				
					amendBtn.addStyleName("link erp-txt-blue");
					horLayout.addComponents(amendBtn);
					if(elementData.getStatus()!=null){
					   if(elementData.getStatus().getName().startsWith("Issued"))
						  amendBtn.setVisible(true);
					  else
						  amendBtn.setVisible(false);
					}else
						amendBtn.setVisible(false);
						amendBtn.addClickListener(e->{
						LCAmendWindow window = 	context.getBean(LCAmendWindow.class, ContractDetailLCView.this);
						//LCAmendWindow window = new LCAmendWindow(context, ContractDetailLCView.this);
						window.initEditLCData(elementData, contract);
						UI.getCurrent().addWindow(window);
					});				
				}
				
				//Reopen Expired LC
				if(elementData.getStatus().getId() == ItemConstants.ITEM_LC_EXPRIED){
					ConfirmButton reopenBtn=new ConfirmButton("Reopen","Do you want to reopen this LC?");				
					reopenBtn.addStyleName("link erp-txt-blue");
					horLayout.addComponents(reopenBtn);
					reopenBtn.addClickListener(e->{
						elementData.setStatus(ItemEnum.getInstance().LC_BANK_ISSUED.getItem());
						lcService.save(elementData);
						refresh(contract);
					});				
				}
				
				if(elementData.getStatus().getId() == ItemConstants.ITEM_LC_Approved){
					Button EditBtn=new Button(StringConstants.Request_Issue);
					horLayout.addComponents(EditBtn);
					EditBtn.addStyleName("link erp-txt-blue");
					EditBtn.addClickListener(e->{
						IssueLCWindow issueLCWindow = new IssueLCWindow(context, ContractDetailLCView.this);
						issueLCWindow.initBrowseData(elementData);
						issueLCWindow.setWidth("1200");
						UI.getCurrent().addWindow(issueLCWindow);
					});
				}
				
				// 出口合同LC界面已经Issue的LC增加导出交单审核表的功能
				if(contract.getRoleId() != null && contract.getRoleId().getId() == ItemEnum.getInstance().CONTRACT_ROLE_SELLER.getId()
						&& elementData.getStatus().getId() == ItemEnum.getInstance().LC_BANK_ISSUED.getId()
						&& contract.getStatusId().getId() != ItemConstants.CONTRACT_STATUS_TERMINATE ){
					Button download=new Button(StringConstants.DOWNLOAD);
					horLayout.addComponents(download);
					
					download.addStyleName("link erp-txt-blue");
					
					StreamSourceAsWordTemplate wordTemplate = context.getBean(StreamSourceAsWordTemplate.class);
					ExportApproval exportApproval = context.getBean(ExportApproval.class);
					
					// 根据合同数据以及模板文件，进行初始化
					wordTemplate.initData(exportApproval.getConfig(elementData), "Export Approval_201801.docx");

					String lcReference = StringUtils.ObjectToString(elementData.getLcReference()).replaceAll("/", "-");
					DownloaderUtil importApprovalDownloader = new DownloaderUtil(wordTemplate,
							lcReference + "Import_Approval.docx");
					importApprovalDownloader.extend(download);
					
					if(elementData.getPresentationStage()==null||!elementData.getPresentationStage().equals("Submitted")){
						Button presentBtn = new Button(StringConstants.Present);
						presentBtn.addStyleName("link erp-txt-blue");
						horLayout.addComponents(presentBtn);
						presentBtn.addClickListener(e -> {
							UpdateLCPresent window = new UpdateLCPresent(context);;
							window.initDate(elementData);
							UI.getCurrent().addWindow(window);
						});
					}
				}

				return horLayout;
			}
		});

		table.setVisibleColumns("lcReference", "lcShortDesc", "lcDate", "imported", "status", "issuingBank", "lcAmount",
				"currency", "type", "expiryDateDesc","actualLCExpiryDate","requestor", "action");
		table.setWidth("100%");
		table.setPageLength(14);

	}

	public void initDate(Contract contract) {
		this.contract = contract;
		container.removeAllItems();
		// 鏈夎锛屾殏涓斿睆钄斤紝鍚庣画淇
		container.addAll(lcResourceService.findLCByContract(contract));
		if(contract.getStatusId().getId() == ItemConstants.CONTRACT_STATUS_TERMINATE ){
			newLC.setVisible(false);
		}else{
			newLC.setVisible(true);
		}
	}

	public Contract getContract() {
		return contract;
	}

	public void setContract(Contract contract) {
		this.contract = contract;
	}

	public AddLCWindow getAddLCWindow() {
		return addLCWindow;
	}

	public void setAddLCWindow(AddLCWindow addLCWindow) {
		this.addLCWindow = addLCWindow;
	}

	@Override
	public void refresh(Contract contract) {
		initDate(contract);
	}

}