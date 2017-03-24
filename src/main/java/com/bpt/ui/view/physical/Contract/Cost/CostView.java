package com.bpt.ui.view.physical.Contract.Cost;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;

import com.bpt.entity.Contract;
import com.bpt.entity.ContractCost;
import com.bpt.entity.Item;
import com.bpt.entity.ItemGroup;
import com.bpt.service.ContractCostService;
import com.bpt.service.ItemService;
import com.bpt.ui.view.BaseView;
import com.bpt.ui.view.physical.PhysicalView;
import com.constant.ItemConstants;
import com.vaadin.data.util.BeanItemContainer;
import com.vaadin.navigator.ViewChangeListener.ViewChangeEvent;
import com.vaadin.server.FontAwesome;
import com.vaadin.spring.annotation.SpringView;
import com.vaadin.spring.annotation.UIScope;
import com.vaadin.ui.Button;
import com.vaadin.ui.CssLayout;
import com.vaadin.ui.CustomComponent;
import com.vaadin.ui.HorizontalLayout;
import com.vaadin.ui.Label;
import com.vaadin.ui.MenuBar;
import com.vaadin.ui.Table;
import com.vaadin.ui.Table.ColumnGenerator;
import com.vaadin.ui.UI;
import com.vaadin.ui.VerticalLayout;
import com.vaadin.ui.MenuBar.Command;
import com.vaadin.ui.MenuBar.MenuItem;

@SuppressWarnings("serial")
@UIScope
@SpringView(name = CostView.CONTRACTCOST_VIEW)
public class CostView extends CustomComponent implements BaseView, CostRefresh {
	public final static String CONTRACTCOST_VIEW = "ContractCostView";

	private ApplicationContext context;

	private ItemService itemService;

	private ContractCostService contractCostService;

	private MenuBar status;
	private BeanItemContainer<ContractCost> container;

	public CostView(@Autowired ApplicationContext context) {
		this.context = context;
		itemService = context.getBean(ItemService.class);
		contractCostService = context.getBean(ContractCostService.class);

		setSizeFull();

		// 主布局
		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.addStyleName("erp-box-block");
		setCompositionRoot(mainLayout);
		mainLayout.setSizeFull();
		mainLayout.setSpacing(true);

		// 工具条布局
		CssLayout barlayout = new CssLayout();
		barlayout.setWidth("100%");
		mainLayout.addComponent(barlayout);

		// 选项
		MenuBar menuBar = buildMenuBar();
		barlayout.addComponent(menuBar);

		// 添加
		Button addCost = new Button("New Cost");
		barlayout.addComponent(addCost);
		addCost.setIcon(FontAwesome.PLUS);
		addCost.addStyleName("erp-btn erp-primary erp-pull-right");
		addCost.addClickListener(e -> {
			AddCostWindow addCostWindow = new AddCostWindow(context, CostView.this);
			addCostWindow.initNewCost(null);
			addCostWindow.setWidth("500px");
			UI.getCurrent().addWindow(addCostWindow);
		});

		// 表格数据布局
		VerticalLayout contentLayout = new VerticalLayout();
		contentLayout.setSpacing(true);
		contentLayout.setSizeFull();
		mainLayout.addComponent(contentLayout);
		mainLayout.setExpandRatio(contentLayout, 1f);

		// 数据表
		Table table = buildTable();
		table.setSizeFull();
		contentLayout.addComponent(table);
		contentLayout.setExpandRatio(table, 1f);

		initDate();
	}

	private Table buildTable() {
		Table table = new Table();
		table.addStyleName("erp-table erp-table-striped");

		container = new BeanItemContainer<ContractCost>(ContractCost.class);
		table.setContainerDataSource(container);

		table.setColumnHeader("contractResource", "Cost Center");
		table.setColumnHeader("costType", "Cost Type");
		table.setColumnHeader("counterparty", "Counterparty");
		table.setColumnHeader("date", "Charge Time");
		table.setColumnHeader("unit_price", "Unit Price");
		table.setColumnHeader("quantity", "Quantity");
		table.setColumnHeader("amount", "Amount");
		table.setColumnHeader("currency", "Currency");
		table.setColumnHeader("detail", "Detail");
		table.setColumnHeader("paymentTerm", "Payment Term");
		table.setColumnHeader("status", "Status");
		table.setColumnHeader("Action", "Action");

		table.addStyleName("components-inside");
		table.setPageLength(3);

		table.addGeneratedColumn("contractResource", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				ContractCost elementData = (ContractCost) itemId;
				if (elementData.getContractresource() != null) {
					return new Label(elementData.getContractresource().getResourceRef());
				} else {
					return new Label(
							elementData.getContract() == null ? null : elementData.getContract().getContractId());
				}

			}
		});

		table.addGeneratedColumn("costType", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				ContractCost elementData = (ContractCost) itemId;
				if (elementData.getCostType() == null)
					return new Label();
				else
					return new Label(elementData.getCostType().getName());
			}
		});

		table.addGeneratedColumn("counterparty", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				ContractCost elementData = (ContractCost) itemId;
				if (elementData.getCompany() == null)
					return new Label();
				else
					return new Label(elementData.getCompany().getCompanyCode());
			}
		});

		table.addGeneratedColumn("currency", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				ContractCost elementData = (ContractCost) itemId;
				if (elementData.getCurrency() == null)
					return new Label();
				else
					return new Label(elementData.getCurrency().getName());
			}
		});

		table.addGeneratedColumn("paymentTerm", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				ContractCost elementData = (ContractCost) itemId;
				if (elementData.getPaymentTerm() == null)
					return new Label();
				else
					return new Label(elementData.getPaymentTerm().getName());
			}
		});

		table.addGeneratedColumn("status", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				ContractCost elementData = (ContractCost) itemId;
				if (elementData.getStatus() == null)
					return new Label();
				else
					return new Label(elementData.getStatus().getName());
			}
		});

		table.addGeneratedColumn("Action", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				ContractCost elementData = (ContractCost) itemId;
				HorizontalLayout operationLayout = new HorizontalLayout();

				if (elementData.getCostType() != null && elementData.getCostType().getItemGroup() != null
						&& elementData.getCostType().getItemGroup().getId() == ItemConstants.GROUP_OTHER_COST_TYPE) {
					Button editButton = new Button("Edit");
					operationLayout.addComponent(editButton);
					editButton.addClickListener(e -> {
						AddCostWindow addCostWindow = new AddCostWindow(context, CostView.this);
						addCostWindow.initEditData(elementData);
						addCostWindow.setWidth("500");
						UI.getCurrent().addWindow(addCostWindow);
					});
					editButton.addStyleName("link erp-txt-blue");
				}

				Button BrowseBtn = new Button("Browse");
				BrowseBtn.addStyleName("link erp-txt-blue");
				BrowseBtn.addClickListener(e -> {
					BrowseContractCostWindow browseContractCostWindow = new BrowseContractCostWindow();
					browseContractCostWindow.initBrowseData(elementData);
					browseContractCostWindow.setWidth("500px");
					UI.getCurrent().addWindow(browseContractCostWindow);
				});
				operationLayout.addComponent(BrowseBtn);
				return operationLayout;
			}
		});

		table.setVisibleColumns("contractResource", "costType", "counterparty", "date", "unit_price", "quantity",
				"amount", "currency", "detail", "paymentTerm", "status", "Action");

		return table;
	}

	private MenuBar buildMenuBar() {

		status = new MenuBar();
		status.addStyleName("erp-menubar");

		ItemGroup group = new ItemGroup();
		group.setId(ItemConstants.GROUP_COST_STATUS);
		List<Item> statusList = itemService.findByItemGroup(group);
		for (Item costStatus : statusList) {
			status.addItem(costStatus.getName(), new SearchCommand(costStatus)).setCheckable(true);
		}

		return status;
	}

	class SearchCommand implements Command {

		private Item costStatus;

		public SearchCommand(Item costStatus) {
			this.costStatus = costStatus;
		}

		@Override
		public void menuSelected(MenuItem selectedItem) {

			for (MenuItem item : status.getItems()) {
				item.setChecked(false);
			}

			selectedItem.setChecked(true);

			container.removeAllItems();
			container.addAll(contractCostService.findByStatus(costStatus));
		}

	}

	public void initDate() {
		container.removeAllItems();
		container.addAll(contractCostService.findAll());
	}

	@Override
	public void enter(ViewChangeEvent event) {
	}

	@Override
	public void refresh(Contract contract) {
		initDate();
	}

	@Override
	public String getPathName() {
		return "Cost Book";
	}

	@Override
	public FontAwesome getPathIcon() {
		return null;
	}

	@Override
	public String getViewName() {
		return CONTRACTCOST_VIEW;
	}

	@Override
	public String getParentViewName() {
		return PhysicalView.PHYSICAL_VIEW;
	}
}
