package com.bpt.ui.view.finance.blpool;

import java.util.List;

import javax.annotation.PostConstruct;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.tepi.filtertable.paged.PagedFilterControlConfig;

import com.bpt.entity.Contract;
import com.bpt.entity.Item;
import com.bpt.service.BLPoolService;
import com.bpt.service.ContractService;
import com.bpt.service.ItemGroupService;
import com.bpt.service.ItemService;
import com.bpt.ui.component.ErpPagedFilterTable;
import com.bpt.ui.view.BaseView;
import com.bpt.ui.view.finance.FinanceView;
import com.bpt.ui.view.physical.Contract.ContractDetail;
import com.bpt.ui.view.physical.Contract.LC.LCDecorator;
import com.bpt.util.FormatUtil;
import com.constant.StringConstants;
import com.vaadin.v7.data.util.BeanItemContainer;
import com.vaadin.v7.data.util.IndexedContainer;
import com.vaadin.v7.event.ItemClickEvent;
import com.vaadin.v7.event.ItemClickEvent.ItemClickListener;
import com.vaadin.navigator.ViewChangeListener.ViewChangeEvent;
import com.vaadin.server.FontAwesome;
import com.vaadin.spring.annotation.SpringView;
import com.vaadin.spring.annotation.UIScope;
import com.vaadin.ui.Button;
import com.vaadin.ui.CssLayout;
import com.vaadin.ui.CustomComponent;
import com.vaadin.v7.ui.Table;
import com.vaadin.v7.ui.HorizontalLayout;
import com.vaadin.v7.ui.Label;
import com.vaadin.ui.MenuBar;
import com.vaadin.ui.UI;
import com.vaadin.v7.ui.VerticalLayout;
import com.vaadin.ui.Window;
import com.vaadin.v7.ui.Table.ColumnGenerator;
import com.vaadin.ui.MenuBar.Command;
import com.vaadin.ui.MenuBar.MenuItem;
import com.vaadin.ui.Window.CloseEvent;
import com.vaadin.ui.Window.CloseListener;

@SuppressWarnings("serial")
@UIScope
@SpringView(name = BLPoolView.BL_POOL_VIEW)
public class BLPoolView extends CustomComponent implements BaseView {
	public final static String BL_POOL_VIEW = "bLPoolView";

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

	private ErpPagedFilterTable<IndexedContainer> table;
	private BeanItemContainer<BLPoolResponse> container;
	private BLPoolRequest bLPoolRequest = new BLPoolRequest();

	@PostConstruct
	private void init() {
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

	}

	@SuppressWarnings("unchecked")
	private ErpPagedFilterTable<IndexedContainer> buildPagedFilterTable() {

		ErpPagedFilterTable<IndexedContainer> table = context.getBean(ErpPagedFilterTable.class,
				"b6165024-98f9-11e7-8868-005056be5fdf");

		table.setSizeFull();
		table.setFilterBarVisible(true);

		table.setFilterDecorator(new LCDecorator());
		container = new BeanItemContainer<>(BLPoolResponse.class);
		table.setContainerDataSource(container);

		// 控制标题
		table.setColumnHeader("bLRef", StringConstants.BL_REF);
		table.setColumnHeader("contractRef", StringConstants.CONTRACT_REFERENCE);
		table.setColumnHeader("resourceRef", StringConstants.RESOURCE_REF);
		table.setColumnHeader("commodity", StringConstants.COMMODITY);
		table.setColumnHeader("vessel", StringConstants.Vessel);
		table.setColumnHeader("issueDate", StringConstants.ISSUE_DATE);
		table.setColumnHeader("weight", StringConstants.BL_WEIGHT);
		table.setColumnHeader("dischargePort", StringConstants.BL_DISCHARGE_PORT);
		table.setColumnHeader("loadingPort", StringConstants.LOADING_PORT);

		table.addGeneratedColumn("weight", new ColumnGenerator() {
			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				BLPoolResponse bLPoolResponse = (BLPoolResponse) itemId;
				return new Label(FormatUtil.formatBigDecimal(bLPoolResponse.getWeight()));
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
		
		table.setVisibleColumns("bLRef", "status", "contractRef", "resourceRef", "commodity", "vessel", "issueDate",
				"weight", "loadingPort", "dischargePort");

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

		Button addBLBtn = new Button("Add BL");
		addBLBtn.setIcon(FontAwesome.PLUS);
		addBLBtn.addStyleName("erp-btn erp-primary erp-pull-right");
		addBLBtn.addClickListener((e) -> {
			Window window = context.getBean(AddBLWindow.class);
			UI.getCurrent().addWindow(window);
			window.addCloseListener(new CloseListener() {
				@Override
				public void windowClose(CloseEvent e) {
					refreshData();
				}
			});

		});
		mainLayout.addComponent(addBLBtn);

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
		return BL_POOL_VIEW;
	}

	@Override
	public String getParentViewName() {
		return FinanceView.FINANCE_VIEW;
	}

}
