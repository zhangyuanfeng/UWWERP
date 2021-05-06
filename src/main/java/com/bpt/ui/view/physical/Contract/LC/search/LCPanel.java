package com.bpt.ui.view.physical.Contract.LC.search;

import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.annotation.PostConstruct;

import org.activiti.engine.HistoryService;
import org.activiti.engine.TaskService;
import org.activiti.engine.history.HistoricProcessInstance;
import org.activiti.engine.task.Task;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;
import org.tepi.filtertable.paged.PagedFilterControlConfig;

import com.bpt.entity.Contract;
import com.bpt.entity.Item;
import com.bpt.entity.LcResourceMapping;
import com.bpt.entity.Letterofcredit;
import com.bpt.entity.User;
import com.bpt.service.ActivityControlService;
import com.bpt.service.ItemService;
import com.bpt.service.LCResourceService;
import com.bpt.service.LCService;
import com.bpt.service.LetterofcreditHistoryService;
import com.bpt.ui.component.ConfirmButton;
import com.bpt.ui.component.CustFileDownloader;
import com.bpt.ui.component.ErpPagedFilterTable;
import com.bpt.ui.component.NumberLabel;
import com.bpt.ui.menu.MainMenu;
import com.bpt.ui.view.physical.Contract.LC.AddLCWindow;
import com.bpt.ui.view.physical.Contract.LC.BrowseLCWindow;
import com.bpt.ui.view.physical.Contract.LC.ContractDetailLCView;
import com.bpt.ui.view.physical.Contract.LC.IssueLCWindow;
import com.bpt.ui.view.physical.Contract.LC.LCDecorator;
import com.bpt.ui.view.physical.Contract.LC.LCView;
import com.bpt.ui.view.physical.Contract.LC.UpdateLCPresent;
import com.bpt.ui.view.physical.Contract.LC.lcamend.LCAmendResubmitWindow;
import com.bpt.ui.view.physical.Contract.LC.lcamend.LCAmendWindow;
import com.bpt.ui.view.physical.Contract.log.LogWindow;
import com.bpt.ui.view.report.export.TableExport;
import com.bpt.util.EnumUtil;
import com.bpt.util.StringUtils;
import com.constant.ItemConstants;
import com.constant.LCStatus;
import com.constant.StringConstants;
import com.vaadin.v7.data.util.BeanItemContainer;
import com.vaadin.v7.data.util.IndexedContainer;
//import com.vaadin.server.FileDownloader;
import com.vaadin.server.FontAwesome;
import com.vaadin.server.StreamResource;
import com.vaadin.server.VaadinSession;
import com.vaadin.ui.Alignment;
import com.vaadin.ui.Button;
import com.vaadin.ui.CssLayout;
import com.vaadin.ui.CustomComponent;
import com.vaadin.v7.ui.Table;
import com.vaadin.v7.ui.Table.ColumnGenerator;
import com.vaadin.v7.ui.HorizontalLayout;
import com.vaadin.v7.ui.Label;
import com.vaadin.ui.MenuBar;
import com.vaadin.ui.MenuBar.Command;
import com.vaadin.ui.MenuBar.MenuItem;
import com.vaadin.ui.UI;
import com.vaadin.v7.ui.VerticalLayout;
import com.vaadin.ui.Window;

@SuppressWarnings("serial")
@Component
@Scope("prototype")
public class LCPanel extends CustomComponent {
	@Autowired
	private ApplicationContext context;
	@Autowired
	private LCService lcService;
	@Autowired
	private LetterofcreditHistoryService lcHistService;
	@Autowired
	private ItemService itemService;
	@Autowired
	private HistoryService historyService;
	@Autowired
	private TaskService taskService;
	@Autowired
	private EnumUtil eu;
	@Autowired
	private ActivityControlService activityControlService;
	@Autowired
	private LCResourceService lcResourceService;
	
	private BeanItemContainer<LCResponse> container;

	private LCRequest lcRequest = new LCRequest();
	private Button setLCRequest;
	private Button addLC;
	private LCView lcView;
	private MenuBar statusMenuBar;
	private TableExport tableExport;
	private Item lcRole;
	private MainMenu mainMenu;

	private ErpPagedFilterTable<IndexedContainer> table;

	public LCPanel(Item lcRole, LCView lcView) {
		this.lcRole = lcRole;
		this.lcView = lcView;
	}

	public LCRequest getLcRequest() {
		return lcRequest;
	}
	
	private User getCurrentUser() {
		return (User) VaadinSession.getCurrent().getAttribute(User.class.getName());
	}

	public void updateData() {
		mainMenu = (MainMenu) UI.getCurrent().getData();
		lcRequest.setCompanyTeamId(mainMenu.getCompanyTeamId());		
		lcRequest.setCurrentUserId(getCurrentUser().getId());
		List<LCResponse> lcResponses = lcService.findLCBySql(lcRequest);
		container.removeAllItems();
		container.addAll(lcResponses);
	}

	@PostConstruct
	private void init() {
		mainMenu = (MainMenu) UI.getCurrent().getData();
		lcRequest.setCompanyTeamId(mainMenu.getCompanyTeamId());		
		lcRequest.setCurrentUserId(getCurrentUser().getId());
		initUI();
		initEvent();
	}

	private void initEvent() {
		setLCRequest.addClickListener(e -> {
			Window window = context.getBean(LCRequestWindow.class, this);
			UI.getCurrent().addWindow(window);
		});
		addLC.addClickListener(e -> {
			AddLCWindow addLCWindow = new AddLCWindow(context, lcView);
			addLCWindow.initDate(null);
			addLCWindow.setWidth("1200");
			UI.getCurrent().addWindow(addLCWindow);
		});
	}

	private void initUI() {
		setSizeFull();

		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.setSpacing(true);
		mainLayout.addStyleName("erp-box-block");
		mainLayout.setSizeFull();
		setCompositionRoot(mainLayout);

		// 选项
		CssLayout menuBar = buildMenuBar();
		mainLayout.addComponent(menuBar);

		// 表格
		String tableCode = "";
		if (lcRole.getId().intValue() == ItemConstants.ITEM_LC_IMPORT)
			tableCode = "cf2d7485-896f-11e7-8868-005056be5fdf";
		else if (lcRole.getId().intValue() == ItemConstants.ITEM_LC_EXPORT)
			tableCode = "d3d6f7f2-896f-11e7-8868-005056be5fdf";
		table = buildPagedFilterTable(tableCode);
		mainLayout.addComponent(table);
		mainLayout.addComponent(table.createControls(new PagedFilterControlConfig()));
		mainLayout.setExpandRatio(table, 1.0f);

		mainLayout.addComponent(buildActionLayout());
	}

	@SuppressWarnings("unchecked")
	private ErpPagedFilterTable<IndexedContainer> buildPagedFilterTable(String tableCode) {
		table = context.getBean(ErpPagedFilterTable.class, tableCode, LCResponse.class);
		table.setSizeFull();
		table.setFilterBarVisible(true);

		table.setFilterDecorator(new LCDecorator());
		LCFilterGenerator lcFilterGenerator = new LCFilterGenerator();
		lcFilterGenerator.setSelectFilterColumns("commodity", "lxStatus", "regardAs", "issuingBank" );
		table.setFilterGenerator(lcFilterGenerator);
		
		table.addGeneratedColumn("latestLCIssueDate", new ColumnGenerator() {
			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				LCResponse lc = (LCResponse) itemId;
				String latestLCIssueDate = lc.getLatestLCIssueDate();
				String txt = "";
				if (!StringUtils.isTrimEmpty(latestLCIssueDate) && latestLCIssueDate.length() > 2) {
					String preName = latestLCIssueDate.substring(0, 2);
					String lastName = latestLCIssueDate.substring(2, latestLCIssueDate.length());

					if (preName.equals("LD")) {
						txt = lastName + " days after B/L Issue Date";
					} else if (preName.equals("CD")) {
						txt = lastName + " days after Contract Date";
					} else if (preName.equals("DD")) {
						txt = "Determine the date " + lastName;
					} else if (preName.equals("BD")) {
						txt = lastName + " days before Laycan Start";
					} else if (preName.equals("SD")) {
						txt = lastName + " days after Vessel Pass SG";
					} else if (preName.equals("DC")) {
						txt = lastName + " days after Custom Declaration";
					}else if (preName.equals("VN")) {
						txt = lastName + " days after Vessel Nomination";
					}
				}
				return new Label(txt);
			}
		});

		table.addGeneratedColumn("action", new ColumnGenerator() {

			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				LCResponse lc = (LCResponse) itemId;
				Letterofcredit elementData = lcService.findById(lc.getLcId());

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
				
				if (elementData.getStatus() != null) {
					if (elementData.getStatus().getId() == ItemConstants.ITEM_LC_DRAFT
							|| elementData.getStatus().getId() == ItemConstants.ITEM_LC_Rejected
							|| elementData.getStatus().getId() == ItemConstants.ITEM_LC_BANK_REJECT
							|| elementData.getStatus().getId() == ItemConstants.ITEM_LC_Approved) {
						Button EditBtn = new Button(StringConstants.EDIT);
						horLayout.addComponents(EditBtn);
						EditBtn.addStyleName("link erp-txt-blue");
						EditBtn.addClickListener(e -> {
							AddLCWindow addLCWindow = new AddLCWindow(context, lcView);
							addLCWindow.initEditLCData(elementData, null);
							addLCWindow.setWidth("1200");
							UI.getCurrent().addWindow(addLCWindow);
						});
					}

					// Query 历史流程审批
					if (elementData.getStatus().getId() != ItemConstants.ITEM_LC_DRAFT 
							&& elementData.getStatus().getId() != ItemConstants.ITEM_LC_AMEND_REJECT 
							&& elementData.getStatus().getId() != ItemConstants.ITEM_LC_AMEND
							&& elementData.getStatus().getId() != ItemConstants.ITEM_LC_AMEND_SUBMIT 
							&& lcRole.getId() == ItemConstants.ITEM_LC_IMPORT
							) {
						Button queryBtn = new Button("Query");
						horLayout.addComponent(queryBtn);
						queryBtn.addStyleName("link erp-txt-blue");

						queryBtn.addClickListener((e) -> {
							
							Contract contract = null;					
							List<LcResourceMapping> LcResourceMappingList = lcResourceService.findByLetterofcredit(elementData);

							for (LcResourceMapping lcresource : LcResourceMappingList) {
								if (contract == null && lcresource.getResource() != null && lcresource.getResource().getContract() != null)
									contract = lcresource.getResource().getContract();
									break;
							}
							
							if(contract!=null) {
								String flowName = activityControlService.findByTeamIdAndProcessName(contract.getProfitCenter(),
										"LCConfirm");
								
								List<HistoricProcessInstance> lcHistoricProcessInstances = historyService
										.createHistoricProcessInstanceQuery()
										// 流程定义名称
										.processDefinitionKey(flowName)
										// 数据类型
										.variableValueEquals("eventType", "LC")
										// 数据主键
										.variableValueEquals("eventId", lc.getLcId().toString()).list();
	
								for (HistoricProcessInstance historicProcessInstance : lcHistoricProcessInstances) {
									Window window = context.getBean(LogWindow.class, historicProcessInstance.getId());
									UI.getCurrent().addWindow(window);
								}
							}
						});
					}else if((elementData.getStatus().getId() == ItemConstants.ITEM_LC_AMEND_REJECT 
							|| elementData.getStatus().getId() == ItemConstants.ITEM_LC_AMEND
							|| elementData.getStatus().getId() == ItemConstants.ITEM_LC_AMEND_SUBMIT )
							&& lcRole.getId() == ItemConstants.ITEM_LC_IMPORT){
						Button queryBtn = new Button("Query");
						horLayout.addComponent(queryBtn);
						queryBtn.addStyleName("link erp-txt-blue");
						queryBtn.addClickListener((e) -> {
							
							Contract contract = null;
							
							List<LcResourceMapping> LcResourceMappingList = lcResourceService.findByLetterofcredit(elementData);
							for (LcResourceMapping lcresource : LcResourceMappingList) {
								if (contract == null && lcresource.getResource() != null && lcresource.getResource().getContract() != null)
									contract = lcresource.getResource().getContract();
									break;
							}
							
							if(contract!=null) {
								String flowName = activityControlService.findByTeamIdAndProcessName(contract.getProfitCenter(),
										"LCAmendConfirm");
								
								List<HistoricProcessInstance> lcHistoricProcessInstances = historyService
										.createHistoricProcessInstanceQuery()
										// 流程定义名称
										.processDefinitionKey(flowName)
										// 数据类型
										.variableValueEquals("eventType", "LC")
										// 数据主键
										.variableValueEquals("eventId", lc.getLcId().toString()).list();
	
								for (HistoricProcessInstance historicProcessInstance : lcHistoricProcessInstances) {
									Window window = context.getBean(LogWindow.class, historicProcessInstance.getId());
									UI.getCurrent().addWindow(window);
								}
							}
						});
					}

					if (elementData.getStatus().getId() == ItemConstants.ITEM_Bank_Issued) {
						Button amendBtn = new Button(StringConstants.Amend);
						amendBtn.addStyleName("link erp-txt-blue");
						horLayout.addComponents(amendBtn);
						if (elementData.getStatus() != null) {
							if (elementData.getStatus().getName().startsWith("Issued"))
								amendBtn.setVisible(true);
							else
								amendBtn.setVisible(false);
						} else{
							amendBtn.setVisible(false);
						}
						amendBtn.addClickListener(e -> {
							LCAmendWindow window = context.getBean(LCAmendWindow.class, lcView);
							window.initEditLCData(elementData, null);
							UI.getCurrent().addWindow(window);
						});
						
						if(elementData.getPresentationStage()==null||!elementData.getPresentationStage().equals("Submitted")){
							Button presentBtn = new Button(StringConstants.Present);
							presentBtn.addStyleName("link erp-txt-blue");
							horLayout.addComponents(presentBtn);
							presentBtn.addClickListener(e -> {
								UpdateLCPresent window = new UpdateLCPresent(context);
								window.initDate(elementData);
								UI.getCurrent().addWindow(window);
							});
						}
					}
					
					if (elementData.getStatus().getId() == ItemConstants.ITEM_LC_Approved) {
						Button EditBtn = new Button(StringConstants.Request_Issue);
						horLayout.addComponents(EditBtn);
						EditBtn.addStyleName("link erp-txt-blue");
						EditBtn.addClickListener(e -> {
							IssueLCWindow issueLCWindow = new IssueLCWindow(context, lcView);
							issueLCWindow.initBrowseData(elementData);
							issueLCWindow.setWidth("1200");
							UI.getCurrent().addWindow(issueLCWindow);
						});
					}
					
					if (elementData.getStatus().getId() == ItemConstants.ITEM_LC_AMEND_REJECT) {
						Button amendResubmitBtn = new Button(StringConstants.Amend);
						horLayout.addComponents(amendResubmitBtn);
						amendResubmitBtn.addStyleName("link erp-txt-blue");
						amendResubmitBtn.addClickListener(e -> {
							LCAmendResubmitWindow window = 	context.getBean(LCAmendResubmitWindow.class, lcView);
							window.initEditLCData(elementData, null);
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
							
							updateData();
						});
					}
				}
				
				
				return horLayout;
			}
		});

		container = new BeanItemContainer<>(LCResponse.class);
		table.setContainerDataSource(container);

		table.setColumnHeader("lxStatus", StringConstants.STATUS);
		table.setColumnHeader("resourceRef", StringConstants.RESOURCE_REF);
		table.setColumnHeader("importProvInvPmtDueDate", StringConstants.IMPORT_PROV_INV_PMT_DUE_DATE);
		table.setColumnHeader("contractRef", StringConstants.CONTRACT_REFERENCEE);
		table.setColumnHeader("regardAs", StringConstants.Regard_as_Counterpart);
		table.setColumnHeader("vessel", StringConstants.Vessel);
		table.setColumnHeader("vesselMovement", StringConstants.Vessel_Movement);
		table.setColumnHeader("latestLCIssueDate", StringConstants.LATEST_LC_ISSUE_DATE);

		table.setColumnHeader("lcNo", StringConstants.LC_No);
		table.setColumnHeader("lcDate", StringConstants.LC_Date);
		table.setColumnHeader("beneficiary", StringConstants.Beneficiary);
		table.setColumnHeader("applicant", StringConstants.Applicant);
		table.setColumnHeader("counterCompanyCode", StringConstants.COUNTER_PARTY);
		table.setColumnHeader("commodity", StringConstants.COMMODITY);
		table.setColumnHeader("settlementTimes", StringConstants.Settlement_Times);
		table.setColumnHeader("price", StringConstants.LC_Price);
		table.setColumnHeader("quantity", StringConstants.LC_Quantity);
		table.setColumnHeader("amount", StringConstants.LC_Amount);
		table.setColumnHeader("tolerance", StringConstants.LC_Tolerance);
		table.setColumnHeader("maxamount", StringConstants.MAX_VALUE);
		if (lcRole.getId() == ItemConstants.ITEM_LC_IMPORT) {
			table.setColumnHeader("bl_weight", "BL WMT");
			table.setColumnHeader("blDate", "BL Date");
			table.setColumnHeader("payment_amount", "Total settled value under LC");
		}
		table.setColumnHeader("issuingBank", StringConstants.Issuing_Bank);
		table.setColumnHeader("advisingBank", StringConstants.Advising_Bank);
		
		table.setColumnHeader("expiryDate", StringConstants.Expiry_Date);
		table.setColumnHeader("dueDate", StringConstants.Documents_presentation__due_date);
		table.setColumnHeader("documentsPresentationDate", StringConstants.Arrival_Notice_date);
		table.setColumnHeader("presentedDocsActionDate", StringConstants.Documents_presentation_date);
		table.setColumnHeader("keyinDate", StringConstants.Keyin_Date);
		table.setColumnHeader("updateDate", StringConstants.Update_Date);
		table.setColumnHeader("creater", StringConstants.Creat_By);
		table.setColumnHeader("action", StringConstants.ACTION);
		

		if (lcRole.getId() == ItemConstants.ITEM_LC_IMPORT) {
			table.setVisibleColumns("lxStatus", "resourceRef","importProvInvPmtDueDate", "contractRef","regardAs","vessel", "vesselMovement", "latestLCIssueDate",
					"lcNo", "lcDate", "beneficiary", "applicant",  "commodity", "settlementTimes",
					"price", "quantity", "amount","tolerance","maxamount", "bl_weight","blDate", "payment_amount", "issuingBank","advisingBank",  "expiryDate", "dueDate", "documentsPresentationDate",
					"creater", "keyinDate", "updateDate", "action");
		} else {
			table.setVisibleColumns("lxStatus", "resourceRef","importProvInvPmtDueDate" ,"contractRef","regardAs","vessel", "vesselMovement", "latestLCIssueDate",
					"lcNo", "lcDate", "beneficiary", "applicant", "commodity", "settlementTimes",
					"price", "quantity", "amount","tolerance","maxamount","issuingBank",  "advisingBank", "expiryDate", "dueDate", "presentedDocsActionDate",
					"creater", "keyinDate", "updateDate", "action");
		}

		return table;
	}

	/**
	 * 导出按钮
	 * 
	 * @return
	 */
	private HorizontalLayout buildActionLayout() {
		HorizontalLayout ActionLayout = new HorizontalLayout();
		ActionLayout.addStyleName("erp-mb-15");
		ActionLayout.setWidth("100%");

		Button export = new Button(StringConstants.Export);
		ActionLayout.addComponent(export);
		ActionLayout.setComponentAlignment(export, Alignment.MIDDLE_RIGHT);
		export.addStyleName("erp-btn erp-primary erp-mr-5");

		tableExport = context.getBean(TableExport.class);
		tableExport.initData("LC Report", table);

		CustFileDownloader xlsxDownloader = new CustFileDownloader(new StreamResource(tableExport, "LC_Report.xlsx"));
		xlsxDownloader.extend(export);

		table.addValueChangeListener(e -> {
			ActionLayout.removeAllComponents();

			Button exportBT = new Button(StringConstants.Export);
			ActionLayout.addComponent(exportBT);
			ActionLayout.setComponentAlignment(exportBT, Alignment.MIDDLE_RIGHT);
			exportBT.addStyleName("erp-btn erp-primary erp-mr-5");

			tableExport.clear();
			tableExport.initData("LC Report", table);

			CustFileDownloader downloader = new CustFileDownloader(new StreamResource(tableExport, "LC_Report.xlsx"));
			downloader.extend(exportBT);
		});

		return ActionLayout;
	}

	private CssLayout buildMenuBar() {
		// 工具条布局
		CssLayout mainLayout = new CssLayout();
		mainLayout.setWidth("100%");
		statusMenuBar = new MenuBar();
		statusMenuBar.addStyleName("erp-menubar");
		mainLayout.addComponent(statusMenuBar);
		if (lcRole != null) {
			if (lcRole.getId() == ItemConstants.ITEM_LC_IMPORT) {
				lcRequest.setLcstatus("Import");
				List<Item> statusList = new ArrayList<>();
				statusList.add(itemService.findById(eu.getId(LCStatus.Draft)));
				statusList.add(itemService.findById(eu.getId(LCStatus.pendingApproval)));
				statusList.add(itemService.findById(eu.getId(LCStatus.Approval)));
				statusList.add(itemService.findById(eu.getId(LCStatus.Rejected)));
				statusList.add(itemService.findById(eu.getId(LCStatus.Submit)));
				statusList.add(itemService.findById(eu.getId(LCStatus.bankReject)));
				statusList.add(itemService.findById(eu.getId(LCStatus.issued)));
				statusList.add(itemService.findById(eu.getId(LCStatus.amend)));
				statusList.add(itemService.findById(eu.getId(LCStatus.AmendSubmit)));
				statusList.add(itemService.findById(eu.getId(LCStatus.AmendReject)));
				statusList.add(itemService.findById(eu.getId(LCStatus.Expired)));
				statusList.add(itemService.findById(eu.getId(LCStatus.Cancel)));
				for (Item lcStatus : statusList) {
					statusMenuBar.addItem(lcStatus.getName(), new SearchCommand(lcStatus)).setCheckable(true);
				}
			}
			if (lcRole.getId() == ItemConstants.ITEM_LC_EXPORT) {
				lcRequest.setLcstatus("Export");
				List<Item> statusList = new ArrayList<>();
				statusList.add(itemService.findById(eu.getId(LCStatus.Draft)));
				statusList.add(itemService.findById(eu.getId(LCStatus.recived)));
				statusList.add(itemService.findById(eu.getId(LCStatus.issued)));
				statusList.add(itemService.findById(eu.getId(LCStatus.Submit)));
				statusList.add(itemService.findById(eu.getId(LCStatus.AmendSubmit)));
				statusList.add(itemService.findById(eu.getId(LCStatus.Expired)));
				statusList.add(itemService.findById(eu.getId(LCStatus.Cancel)));

				for (Item lcStatus : statusList) {
					statusMenuBar.addItem(lcStatus.getName(), new SearchCommand(lcStatus)).setCheckable(true);
				}
			}
		}
		lcRequest.setLcRole(lcRole);
		addLC = new Button(StringConstants.New_LC);
		addLC.setIcon(FontAwesome.PLUS);
		addLC.addStyleName("erp-btn erp-primary erp-pull-right");
		mainLayout.addComponent(addLC);

		setLCRequest = new Button(StringConstants.Set_Condition);
		setLCRequest.setIcon(FontAwesome.SEARCH);
		setLCRequest.addStyleName("erp-btn erp-primary erp-pull-right");
		mainLayout.addComponent(setLCRequest);
		return mainLayout;

	}

	// 根据状态搜索lc列表
	class SearchCommand implements Command {
		private Item lcStatus;

		public SearchCommand(Item lcStatus) {
			this.lcStatus = lcStatus;
		}

		@Override
		public void menuSelected(MenuItem selectedItem) {
			for (MenuItem it : statusMenuBar.getItems()) {
				it.setChecked(false);
			}
			if (lcStatus == lcRequest.getStatus()) {
				selectedItem.setChecked(false);
				lcRequest.setStatus(null);
			} else {
				selectedItem.setChecked(true);
				lcRequest.setStatus(lcStatus);
			}
			updateData();
		}

	}

}
