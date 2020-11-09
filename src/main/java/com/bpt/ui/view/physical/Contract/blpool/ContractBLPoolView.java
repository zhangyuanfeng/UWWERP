package com.bpt.ui.view.physical.Contract.blpool;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import javax.annotation.PostConstruct;

import org.activiti.engine.FormService;
import org.activiti.engine.HistoryService;
import org.activiti.engine.RepositoryService;
import org.activiti.engine.TaskService;
import org.activiti.engine.history.HistoricProcessInstance;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.util.ObjectUtils;
import org.tepi.filtertable.paged.PagedFilterControlConfig;

import com.bpt.entity.BLTransfer;
import com.bpt.entity.Contract;
import com.bpt.entity.Contractresource;
import com.bpt.entity.Item;
import com.bpt.entity.Ladingbill;
import com.bpt.entity.Letterofcredit;
import com.bpt.entity.User;
import com.bpt.service.BLPoolService;
import com.bpt.service.BLTransferMappingService;
import com.bpt.service.BillLadingService;
import com.bpt.service.ContractService;
import com.bpt.service.ContractresourceService;
import com.bpt.service.ItemGroupService;
import com.bpt.service.ItemService;
import com.bpt.ui.component.ConfirmButton;
import com.bpt.service.LCResourceService;
import com.bpt.ui.component.ErpPagedFilterTable;
import com.bpt.ui.menu.MainMenu;
import com.bpt.ui.view.ExtendedBaseView;
import com.bpt.ui.view.finance.blpool.BLPoolRequest;
import com.bpt.ui.view.finance.blpool.BLPoolResponse;
import com.bpt.ui.view.physical.PhysicalView;
import com.bpt.ui.view.physical.Contract.ContractDetail;
import com.bpt.ui.view.physical.Contract.LC.LCDecorator;
import com.bpt.ui.view.physical.Contract.log.LogWindow;
import com.bpt.util.FormatUtil;
import com.bpt.util.NotificationUtil;
import com.bpt.util.StringUtils;
import com.constant.ItemEnum;
import com.constant.StringConstants;
import com.vaadin.navigator.ViewChangeListener.ViewChangeEvent;
import com.vaadin.server.FontAwesome;
import com.vaadin.server.VaadinSession;
import com.vaadin.spring.annotation.SpringView;
import com.vaadin.spring.annotation.UIScope;
import com.vaadin.ui.Button;
import com.vaadin.ui.CssLayout;
import com.vaadin.ui.MenuBar;
import com.vaadin.ui.MenuBar.Command;
import com.vaadin.ui.MenuBar.MenuItem;
import com.vaadin.ui.UI;
import com.vaadin.ui.Window;
import com.vaadin.v7.data.util.BeanItemContainer;
import com.vaadin.v7.data.util.IndexedContainer;
import com.vaadin.v7.event.ItemClickEvent;
import com.vaadin.v7.event.ItemClickEvent.ItemClickListener;
import com.vaadin.v7.shared.ui.label.ContentMode;
import com.vaadin.v7.ui.CheckBox;
import com.vaadin.v7.ui.HorizontalLayout;
import com.vaadin.v7.ui.Label;
import com.vaadin.v7.ui.Table;
import com.vaadin.v7.ui.Table.ColumnGenerator;
import com.vaadin.v7.ui.VerticalLayout;

@SuppressWarnings("serial")
@UIScope
@SpringView(name = ContractBLPoolView.CONTRACT_BL_POLL_VIEW)
public class ContractBLPoolView extends ExtendedBaseView implements ContractBLPoolRefresh {

	public final static String CONTRACT_BL_POLL_VIEW = "contractBLPoolView";

	private MenuBar statusMenuBar;

	@Autowired
	private ApplicationContext context;
	@Autowired
	private ItemService itemService;
	@Autowired
	private ItemGroupService itemGroupService;
	@Autowired
	private BLPoolService bLPoolService;
	@Autowired
	private ContractService contractService;
	@Autowired
	private BillLadingService billLadingService;
	@Autowired
	private ContractresourceService contractresourceService;
	@Autowired
	private LCResourceService lcResourceService;
	@Autowired
	private BLTransferMappingService bLTransferMappingService;
	@Autowired
	private HistoryService historyService;
	@Autowired
	private RepositoryService repositoryService;
	@Autowired
	private FormService formService;
	@Autowired
	private TaskService taskService;
	@Autowired
	private BLTransferMappingService blTransferMappingService;
	
	private ErpPagedFilterTable<IndexedContainer> table;
	private BeanItemContainer<BLPoolResponse> container;
	private BLPoolRequest bLPoolRequest = new BLPoolRequest();

	private String counterparty;
	private List<Ladingbill> blList;
	private MainMenu mainMenu;

	@PostConstruct
	private void init() {
		mainMenu = (MainMenu) UI.getCurrent().getData();
		bLPoolRequest.setCurrentUserId(getCurrentUser().getId());
//		bLPoolRequest.setStatus(ItemEnum.getInstance().BL_RECEIVED.getItem());
		setSizeFull();

		// 主布局
		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.setSizeFull();
		mainLayout.addStyleName("erp-box-block");
		mainLayout.setSpacing(true);
		setCompositionRoot(mainLayout);

		CssLayout menuBar = buildMenuBar();
		mainLayout.addComponent(menuBar);

		// 表格
		table = buildPagedFilterTable();
		mainLayout.addComponent(table);
		mainLayout.addComponent(table.createControls(new PagedFilterControlConfig()));
		mainLayout.setExpandRatio(table, 1.0f);

		blList = new ArrayList<>();
	}
	
	private User getCurrentUser() {
		return (User) VaadinSession.getCurrent().getAttribute(User.class.getName());
	}

	@SuppressWarnings("unchecked")
	private ErpPagedFilterTable<IndexedContainer> buildPagedFilterTable() {

		ErpPagedFilterTable<IndexedContainer> table = context.getBean(ErpPagedFilterTable.class,
				"f74be267-99d9-11e7-8868-005056be5fdf");

		table.setSizeFull();
		table.setFilterBarVisible(true);

		table.setFilterDecorator(new LCDecorator());
		container = new BeanItemContainer<>(BLPoolResponse.class);
		table.setContainerDataSource(container);

		// 控制标题
		table.setColumnHeader("isSeleted", StringConstants.IS_SELETED);
		table.setColumnHeader("bLRef", StringConstants.BL_REF);
		table.setColumnHeader("contractRef", StringConstants.CONTRACT_REFERENCE);
		table.setColumnHeader("counterparty", StringConstants.COUNTERPARTY);
		table.setColumnHeader("resourceRef", StringConstants.RESOURCE_REF);
		table.setColumnHeader("commodity", StringConstants.COMMODITY);
		table.setColumnHeader("vessel", StringConstants.Vessel);
		table.setColumnHeader("issueDate", StringConstants.ISSUE_DATE);
		table.setColumnHeader("weight", StringConstants.BL_WEIGHT);
		table.setColumnHeader("issueBank", StringConstants.Issuing_Bank);
		table.setColumnHeader("createDate", StringConstants.Finace_Date);
		table.setColumnHeader("counterparty", StringConstants.Receiver);
		table.setColumnHeader("dhl", StringConstants.DHL_NO);
		table.setColumnHeader("deliverDate", StringConstants.Deliver_Date);
		table.setColumnHeader("action", StringConstants.ACTION);

		table.addGeneratedColumn("isSeleted", new ColumnGenerator() {
			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				BLPoolResponse bLPoolResponse = (BLPoolResponse) itemId;

				HorizontalLayout operationLayout = new HorizontalLayout();

				if (StringUtils.equals(bLPoolResponse.getStatus(), ItemEnum.getInstance().BL_RECEIVED.getName())) {
					CheckBox checkBox = new CheckBox();
					operationLayout.addComponent(checkBox);

					checkBox.addValueChangeListener((e) -> {
						Ladingbill bl = billLadingService.findById(bLPoolResponse.getbLId());
						if (checkBox.getValue()) {
							String tmp = StringUtils.ObjectToString(bLPoolResponse.getCounterparty());

							if (counterparty == null) {
								counterparty = tmp;
							} else {
								if (!counterparty.equals(tmp)) {
									NotificationUtil
											.error("Please select the same Counterparty(" + counterparty + ").");

									checkBox.setValue(false);
									return;
								}
							}

							blList.add(bl);
						} else {
							blList.remove(bl);

							if (blList.isEmpty()) {
								counterparty = null;
							}
						}
					});
				}

				return operationLayout;
			}
		});

		table.addGeneratedColumn("action", new ColumnGenerator() {
			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				BLPoolResponse bLPoolResponse = (BLPoolResponse) itemId;

				HorizontalLayout operationLayout = new HorizontalLayout();

				/** 编辑cost */
				if (StringUtils.equals(bLPoolResponse.getStatus(), ItemEnum.getInstance().BL_RECEIVED.getName())) {
					Button editButton = new Button(StringConstants.Apply);
					operationLayout.addComponent(editButton);
					editButton.addStyleName("link erp-txt-blue");
					editButton.addClickListener(e -> {
						ApplyBLTransferWindow window = context.getBean(ApplyBLTransferWindow.class);
						window.initData(billLadingService.findById(bLPoolResponse.getbLId()));
						window.setWidth("1200");
						UI.getCurrent().addWindow(window);
					});
				}
				
				if (StringUtils.equals(bLPoolResponse.getStatus(), ItemEnum.getInstance().BL_READY_FOR_COLLECTION.getName())||
						StringUtils.equals(bLPoolResponse.getStatus(), ItemEnum.getInstance().BL_LC.getName())||
						StringUtils.equals(bLPoolResponse.getStatus(), ItemEnum.getInstance().BL_DA.getName())
						) {
					ConfirmButton cancelButton = new ConfirmButton(StringConstants.Cancel,"Are you confirm to cancel this BL?");
					operationLayout.addComponent(cancelButton);
					cancelButton.addStyleName("link erp-txt-blue");
					cancelButton.addClickListener(e -> {
						bLPoolService.deleteByLadingbill(billLadingService.findById(bLPoolResponse.getbLId()));
						refresh();
					});
				}

				if (StringUtils.equals(bLPoolResponse.getStatus(), ItemEnum.getInstance().BL_PENDING_APPROVAL.getName())) {
					Button queryBtn = new Button("Query");
					operationLayout.addComponent(queryBtn);
					queryBtn.addStyleName("link erp-txt-blue");
					queryBtn.addClickListener(e -> {
						List<HistoricProcessInstance> contractHistoricProcessInstances = new ArrayList<>();
						Ladingbill bl = billLadingService.findById(bLPoolResponse.getbLId());
						BLTransfer blTransfer = blTransferMappingService.findBLTransferByBL(bl);
						if(blTransfer!=null){
						contractHistoricProcessInstances.addAll(historyService.createHistoricProcessInstanceQuery()
								// 流程定义名称
								.processDefinitionKey("BLTransferConfirm")
								// 数据类型
								.variableValueEquals("eventType", "BLTransfer")
								// 数据主键
								.variableValueEquals("eventId", blTransfer.getId()).list());
						}
						
						for (HistoricProcessInstance historicProcessInstance : contractHistoricProcessInstances) {
							Window window = context.getBean(LogWindow.class, historicProcessInstance);
							UI.getCurrent().addWindow(window);
						}
					});
				}
				
				if (!StringUtils.equals(bLPoolResponse.getStatus(), ItemEnum.getInstance().BL_RECEIVED.getName())
						&&!StringUtils.equals(bLPoolResponse.getStatus(), ItemEnum.getInstance().BL_READY_FOR_COLLECTION.getName())
						&&!StringUtils.equals(bLPoolResponse.getStatus(), ItemEnum.getInstance().BL_DA.getName())
						&&!StringUtils.equals(bLPoolResponse.getStatus(), ItemEnum.getInstance().BL_LC.getName())
						) {
					Button viewButton = new Button(StringConstants.View);
					operationLayout.addComponent(viewButton);
					viewButton.addStyleName("link erp-txt-blue");
					viewButton.addClickListener(e -> {
						ViewBLTransferWindow window = context.getBean(ViewBLTransferWindow.class);
						window.initData(billLadingService.findById(bLPoolResponse.getbLId()));
						window.setWidth("1000");
						UI.getCurrent().addWindow(window);
					});
				}

				return operationLayout;
			}
		});

		table.addGeneratedColumn("issueBank", new ColumnGenerator() {
			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				BLPoolResponse bLPoolResponse = (BLPoolResponse) itemId;
				Contractresource resource = contractresourceService.findByResourceRef(bLPoolResponse.getResourceRef());
				if (resource != null) {
					List<Letterofcredit> lcList = lcResourceService.findIssuedLCByResouce(resource);
					for (Letterofcredit lc : lcList) {
						if (lc.getIssueBank() != null) {
							if(lcList.size()>1 && !bLPoolResponse.getStatus().equalsIgnoreCase("DA/DP") &&(lc.getLcType().getId().intValue() == ItemEnum.getInstance().ITEM_LCTYPE_DA.getId() || lc.getLcType().getId().intValue() == ItemEnum.getInstance().ITEM_LCTYPE_DP.getId())){
								continue;
							}else {
								return new Label(lc.getIssueBank().getCompanyName());
							}
						}
					}
				}
				return new Label("");
			}
		});

		table.addItemClickListener(new ItemClickListener() {
			@Override
			public void itemClick(ItemClickEvent event) {
				if (event.isDoubleClick()) {
					com.vaadin.v7.data.Item item = event.getItem();
					String contractId = (String) item.getItemProperty("contractRef").getValue();
					Contract contract = contractService.findByContractId(contractId);
					UI.getCurrent().getNavigator().navigateTo(ContractDetail.CONTRACT_DETAIL);
					ContractDetail view = (ContractDetail) UI.getCurrent().getNavigator().getCurrentView();
					view.initData(contract);
					view.setSelectedTab(view.getTransferView());
				}

			}
		});

		table.setVisibleColumns("isSeleted", "bLRef", "status", "contractRef", "resourceRef", "commodity", "vessel",
				"issueDate", "weight", "issueBank", "createDate", "counterparty", "dhl", "deliverDate", "action");

		return table;
	}

	private CssLayout buildMenuBar() {
		// 工具条布局
		CssLayout mainLayout = new CssLayout();
		mainLayout.setWidth("100%");
		statusMenuBar = new MenuBar();
		statusMenuBar.addStyleName("erp-menubar");
		mainLayout.addComponent(statusMenuBar);

		List<Item> statusList = itemService.findByItemGroup(itemGroupService.findByName(StringConstants.BL_STATUS));
		for (Item lcStatus : statusList) {
			statusMenuBar.addItem(lcStatus.getName(), new SearchCommand(lcStatus)).setCheckable(true);
		}

		Button applyBtn = new Button("Batch Apply");
		mainLayout.addComponent(applyBtn);
		applyBtn.addStyleName("erp-btn erp-primary erp-pull-right");
		applyBtn.addClickListener(e -> {
			if (ObjectUtils.isEmpty(blList)) {
				NotificationUtil.error("Please select LadingBill.");

				return;
			}

			if (StringUtils.isTrimEmpty(counterparty)) {
				NotificationUtil.error("Please select Counterparty.");

				return;
			}

			ApplyBLTransferWindow window = context.getBean(ApplyBLTransferWindow.class);
			window.initData(blList);
			window.setWidth("1200");
			UI.getCurrent().addWindow(window);
		});

		return mainLayout;
	}

	class SearchCommand implements Command {
		private Item item;

		public SearchCommand(Item item) {
			this.item = item;
		}

		@Override
		public void menuSelected(MenuItem selectedItem) {
			for (MenuItem it : statusMenuBar.getItems()) {
				it.setChecked(false);
			}

			if (bLPoolRequest.getStatus() != null && item.getId() == bLPoolRequest.getStatus().getId()) {
				// 取消选中的状态

				selectedItem.setChecked(false);
				bLPoolRequest.setStatus(null);
			} else {
				// 按特定状态查询
				selectedItem.setChecked(true);
				bLPoolRequest.setStatus(item);
			}
			refreshData();
		}
	}

	@Override
	public void enter(ViewChangeEvent event) {
		refreshData();
	}

	public void refreshData() {
		container.removeAllItems();
		bLPoolRequest.setCompanyTeamId(mainMenu.getCompanyTeamId());
		container.addAll(bLPoolService.findByBLPoolRequest(bLPoolRequest));
	}

	@Override
	public String getPathName() {
		return StringConstants.BL_POOL;
	}

	@Override
	public FontAwesome getPathIcon() {
		return FontAwesome.FILE;
	}

	@Override
	public String getViewName() {
		return CONTRACT_BL_POLL_VIEW;
	}

	@Override
	public String getParentViewName() {
		if(mainMenu.getCompanyTeamId()!=null)
			return PhysicalView.PHYSICAL_VIEW;
		else
			return null;
	}

	@Override
	public void refresh() {
		blList.clear();
		refreshData();
	}

	
}
