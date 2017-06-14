package com.bpt.ui.view.finance.LC;

import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.List;

import org.activiti.engine.TaskService;
import org.activiti.engine.task.Task;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;

import com.bpt.entity.Contract;
import com.bpt.entity.ContractStatus;
import com.bpt.entity.Item;
import com.bpt.entity.Letterofcredit;
import com.bpt.service.ItemService;
import com.bpt.service.LCService;
import com.bpt.ui.view.BaseView;
import com.bpt.ui.view.finance.FinanceView;
import com.bpt.ui.view.physical.Contract.LC.BrowseLCWindow;
import com.bpt.util.EnumUtil;
import com.bpt.util.ListViewAnnotation;
import com.bpt.util.StringUtils;
import com.constant.ItemConstants;
import com.constant.LCStatus;
import com.constant.StringConstants;
import com.vaadin.data.util.BeanItemContainer;
import com.vaadin.navigator.ViewChangeListener.ViewChangeEvent;
import com.vaadin.server.FontAwesome;
import com.vaadin.spring.annotation.SpringView;
import com.vaadin.spring.annotation.UIScope;
import com.vaadin.ui.Button;
import com.vaadin.ui.CustomComponent;
import com.vaadin.ui.HorizontalLayout;
import com.vaadin.ui.Label;
import com.vaadin.ui.MenuBar;
import com.vaadin.ui.MenuBar.Command;
import com.vaadin.ui.MenuBar.MenuItem;
import com.vaadin.ui.Table;
import com.vaadin.ui.Table.ColumnGenerator;
import com.vaadin.ui.UI;
import com.vaadin.ui.VerticalLayout;

@SuppressWarnings("serial")
@UIScope
@SpringView(name = LCFinanceView.FINANCE_LC_VIEW)
// @ListViewAnnotation(pathName="LC Pending
// Update",parentViewName=FinanceView.FINANCE_VIEW , viewName
// =LCFinanceView.FINANCE_LC_VIEW, rowEntityClass = Contract.class)
public class LCFinanceView extends CustomComponent implements BaseView, LCFinanceRefresh {

	public final static String FINANCE_LC_VIEW = "finance_LCView";

	private BeanItemContainer<Letterofcredit> container;

	private ApplicationContext context;

	private Item lcStatus;
	private MenuBar status;
	private Table table;
	private EditLCWindow editLCWindow;

	private ItemService itemService;
	private LCService lcService;

	private TaskService taskService;
	private EnumUtil eu;

	public LCFinanceView(@Autowired ApplicationContext context) {
		this.context = context;

		itemService = context.getBean(ItemService.class);
		lcService = context.getBean(LCService.class);
		taskService = context.getBean(TaskService.class);
		eu = context.getBean(EnumUtil.class);
		setSizeFull();

		// 主布局
		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.addStyleName("erp-box-block");
		setCompositionRoot(mainLayout);
		mainLayout.setSizeFull();
		mainLayout.setSpacing(true);

		// 表格数据布局
		VerticalLayout contentLayout = new VerticalLayout();
		contentLayout.setSpacing(true);
		contentLayout.setSizeFull();
		contentLayout.addComponent(buildMenuBar());
		mainLayout.addComponent(contentLayout);
		mainLayout.setExpandRatio(contentLayout, 1f);

		// 数据表
		Table table = buildTable();
		table.setSizeFull();
		contentLayout.addComponent(table);
		contentLayout.setExpandRatio(table, 1.0f);

		initDate();
	}

	private MenuBar buildMenuBar() {

		status = new MenuBar();
		status.addStyleName("erp-menubar");

		List<Item> statusList = new ArrayList<>();
		statusList.add(itemService.findById(ItemConstants.ITEM_LC_Pending_Approval));
		statusList.add(itemService.findById(ItemConstants.ITEM_LC_Approved));
		statusList.add(itemService.findById(ItemConstants.ITEM_LC_Submited));
		statusList.add(itemService.findById(eu.getId(LCStatus.issued)));

		for (Item item : statusList) {
			status.addItem(item.getName(), new SearchCommand(item)).setCheckable(true);
		}
		return status;

	}

	class SearchCommand implements Command {

		private Item item;

		public SearchCommand(Item item) {
			this.item = item;
		}

		@Override
		public void menuSelected(MenuItem selectedItem) {

			for (MenuItem item : status.getItems()) {
				item.setChecked(false);
			}

			container.removeAllItems();

			if (item == lcStatus) {
				selectedItem.setChecked(false);
				// container.addAll(lcService.findAll());
				initDate();
				lcStatus = null;
			} else {
				selectedItem.setChecked(true);
				// container.addAll(lcService.findByStatus(item));
				findByType(item);
				lcStatus = item;
			}
		}

	}

	private void findByType(Item item) {
		container.removeAllItems();
		if (item.getId() == ItemConstants.ITEM_LC_Pending_Approval) {
			List<Letterofcredit> lclist = lcService.findByStatus(item);
			for (Letterofcredit pendingLc : lclist) {
				List<Task> taskList = taskService.createTaskQuery().taskDefinitionKeyLike("Update%")
						.processVariableValueEquals("eventType", "LC")
						.processVariableValueEquals("eventId", new Integer(pendingLc.getId()).toString()).list();
				if (taskList.size() > 0) {
					container.addBean(pendingLc);
				}
			}
		} else {
			container.addAll(lcService.findByStatus(item));
		}
	}

	private Table buildTable() {
		Table table = new Table();

		// 表格样式
		table.setSizeFull();
		table.addStyleName("erp-table erp-table-striped");
		table.setWidth("100%");

		//
		container = new BeanItemContainer<Letterofcredit>(Letterofcredit.class);
		table.setContainerDataSource(container);

		table.setColumnHeader("id", StringConstants.LC_ID);
		table.setColumnHeader("lcReference", StringConstants.LC_Reference);
		table.setColumnHeader("lcDate", StringConstants.LC_Date);
		table.setColumnHeader("beneficiary", StringConstants.Beneficiary);
		table.setColumnHeader("imported", StringConstants.Import_Export);
		table.setColumnHeader("status", StringConstants.STATUS);
		table.setColumnHeader("issuingBank", StringConstants.Issuing_Bank);
		table.setColumnHeader("lcAmount", StringConstants.LC_Amount);
		table.setColumnHeader("settledAmt", StringConstants.Settled_Amount);
		table.setColumnHeader("currency", StringConstants.LC_Currency);
		table.setColumnHeader("type", StringConstants.LC_Type);
		table.setColumnHeader("actualLCExpiryDate", StringConstants.Expiry_Date);
		table.setColumnHeader("createBy", StringConstants.Operater);
		table.setColumnHeader("action", StringConstants.ACTION);

		table.addGeneratedColumn("beneficiary", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				Letterofcredit elementData = (Letterofcredit) itemId;
				if (elementData.getApplicant() == null)
					return new Label();
				else {
					return new Label(elementData.getApplicant().getCompanyCode());
				}
			}
		});

		table.addGeneratedColumn("status", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				Letterofcredit elementData = (Letterofcredit) itemId;
				return new Label(elementData.getStatus().getName());

			}
		});

		table.addGeneratedColumn("lcAmount", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				Letterofcredit elementData = (Letterofcredit) itemId;
				DecimalFormat format = new DecimalFormat("#.00");
				String sMoney = format.format(elementData.getLcAmount());
				return new Label(sMoney);

			}
		});

		table.addGeneratedColumn("issuingBank", new ColumnGenerator() {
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

		table.addGeneratedColumn("currency", new ColumnGenerator() {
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

		table.addGeneratedColumn("type", new ColumnGenerator() {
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

		table.addGeneratedColumn("createBy", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				Letterofcredit elementData = (Letterofcredit) itemId;
				if (elementData.getCreateBy() == null)
					return new Label();
				else {
					String Operater = StringUtils.ObjectToString(elementData.getCreateBy().getLastname());
					Operater += StringUtils.ObjectToString(elementData.getCreateBy().getFirstname());

					return new Label(Operater);
				}
			}
		});

		table.addGeneratedColumn("action", new ColumnGenerator() {

			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				Letterofcredit elementData = (Letterofcredit) itemId;

				HorizontalLayout horLayout = new HorizontalLayout();
                // 浏览按钮
				Button BrowseBtn = new Button(StringConstants.Browse);
				horLayout.addComponents(BrowseBtn);
				BrowseBtn.addStyleName("link");
				BrowseBtn.addClickListener(e -> {
					BrowseLCWindow browseLCWindow = new BrowseLCWindow(context);
					browseLCWindow.initBrowseData(elementData);
					browseLCWindow.setWidth("1200px");
					UI.getCurrent().addWindow(browseLCWindow);
				});
                // 编辑按钮
				Button EditBtn = new Button(StringConstants.EDIT);
				horLayout.addComponents(EditBtn);
				EditBtn.addStyleName("link");
				EditBtn.addClickListener(e -> {
					editLCWindow = new EditLCWindow(context, LCFinanceView.this);
					editLCWindow.initEditLCData(elementData);
					editLCWindow.setWidth("1200");
					UI.getCurrent().addWindow(editLCWindow);
				});

				return horLayout;
			}
		});

		table.setVisibleColumns("id", "lcReference", "lcDate", "beneficiary", "imported", "status", "issuingBank",
				"lcAmount", "settledAmt", "currency", "type", "actualLCExpiryDate", "createBy", "action");
		table.setSizeFull();

		return table;
	}

	public void initDate() {
		container.removeAllItems();
		Item lcstatusPendApprove = new Item();
		lcstatusPendApprove.setId(ItemConstants.ITEM_LC_Pending_Approval);
		List<Letterofcredit> lclist = lcService.findByStatus(lcstatusPendApprove);
		for (Letterofcredit pendingLc : lclist) {
			List<Task> taskList = taskService.createTaskQuery().taskDefinitionKeyLike("Update%")
					.processVariableValueEquals("eventType", "LC")
					.processVariableValueEquals("eventId", new Integer(pendingLc.getId()).toString()).list();
			if (taskList.size() > 0) {
				container.addBean(pendingLc);
			}
		}

		Item lcstatusApprove = new Item();
		lcstatusApprove.setId(ItemConstants.ITEM_LC_Approved);
		container.addAll(lcService.findByStatus(lcstatusApprove));
		Item lcstatusSubmit = new Item();
		lcstatusSubmit.setId(ItemConstants.ITEM_LC_Submited);
		container.addAll(lcService.findByStatus(lcstatusSubmit));

		Item lcstatusIssued = new Item();
		lcstatusIssued.setId(eu.getId(LCStatus.issued));
		container.addAll(lcService.findByStatus(lcstatusIssued));
	}

	public EditLCWindow getEditLCWindow() {
		return editLCWindow;
	}

	public void setEditLCWindow(EditLCWindow editLCWindow) {
		this.editLCWindow = editLCWindow;
	}

	@Override
	public void enter(ViewChangeEvent event) {

	}

	@Override
	public String getPathName() {
		return StringConstants.LC_Pending_Update;
	}

	@Override
	public FontAwesome getPathIcon() {
		return null;
	}

	@Override
	public String getViewName() {
		return FINANCE_LC_VIEW;
	}

	@Override
	public String getParentViewName() {
		return FinanceView.FINANCE_VIEW;
	}

	@Override
	public void refresh() {
		initDate();
	}

}
