package com.bpt.ui.view.physical.Contract.Cost;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;

import com.bpt.entity.Contract;
import com.bpt.entity.ContractCost;
import com.bpt.entity.ItemGroup;
import com.bpt.service.ContractCostService;
import com.bpt.service.ContractService;
import com.bpt.ui.view.BaseView;
import com.bpt.ui.view.physical.PhysicalView;
import com.bpt.util.ERPPanel;
import com.constant.ItemConstants;
import com.vaadin.data.util.BeanItemContainer;
import com.vaadin.navigator.ViewChangeListener.ViewChangeEvent;
import com.vaadin.server.FontAwesome;
import com.vaadin.spring.annotation.SpringView;
import com.vaadin.spring.annotation.UIScope;
import com.vaadin.ui.Button;
import com.vaadin.ui.CustomComponent;
import com.vaadin.ui.GridLayout;
import com.vaadin.ui.HorizontalLayout;
import com.vaadin.ui.Label;
import com.vaadin.ui.Table;
import com.vaadin.ui.Table.ColumnGenerator;
import com.vaadin.ui.TextField;
import com.vaadin.ui.UI;
import com.vaadin.ui.VerticalLayout;

@SuppressWarnings("serial")
@UIScope
@SpringView(name = CostView.CONTRACTCOST_VIEW)
public class CostView extends CustomComponent implements BaseView, CostRefresh {
	public final static String CONTRACTCOST_VIEW = "ContractCostView";

	private GridLayout grid;
	private ApplicationContext context;
	private TextField searchText;
	
	private ContractService contractService;
	
	private ContractCostService contractCostService;
	
	private Label ContractReference;
	
	// 2017-02-24 BE-67
	private ERPPanel panel;
	private BeanItemContainer<ContractCost> container;
	private Table table;
	
	private ERPPanel otherPanel;
	private BeanItemContainer<ContractCost> otherContainer;
	private Table otherTable ;

	public CostView(@Autowired ApplicationContext context) {
		this.context = context;

		contractCostService = context.getBean(ContractCostService.class);

		setCaption("Contract Cost");
		setSizeFull();

		// 主布局
		VerticalLayout mainLayout = new VerticalLayout();
		setCompositionRoot(mainLayout);
		mainLayout.addStyleName("erp-box-block erp-gridLayout v-scrollable erp-componentAutoHeight");
		mainLayout.setSizeFull();
		mainLayout.setSpacing(true);

		// 2017-02-24 BE-67
		// 自定义容器
		panel = new ERPPanel();
		mainLayout.addComponent(panel);
		panel.setHeader("Commodity Cost");
		panel.setHeight("");
		panel.setPanelHeight("250px");
		panel.setHeader("Contract Reference");
		
		// 表格
		table = new Table();
		panel.addBodyContent(table);
		table.setWidth("100%");
		table.addStyleName("erp-table erp-table-striped erp-mb-10");

		container = new BeanItemContainer<ContractCost>(ContractCost.class);
		table.setContainerDataSource(container);

		table.setColumnHeader("contractResource", "Cost Center");
		table.setColumnHeader("costType", "Cost Type");
		table.setColumnHeader("counterparty", "Counterparty");
		table.setColumnHeader("date", "Charge Time");
		table.setColumnHeader("amount", "Amount");
		table.setColumnHeader("currency", "Currency");
		table.setColumnHeader("detail", "Detail");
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
					return new Label(elementData.getContract().getContractId());
				}

			}
		});

		table.addGeneratedColumn("costType", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				ContractCost elementData = (ContractCost) itemId;
				return new Label(elementData.getCostType().getName());

			}
		});

		table.addGeneratedColumn("counterparty", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				ContractCost elementData = (ContractCost) itemId;
				return new Label(elementData.getCompany().getCompanyCode());

			}
		});

		table.addGeneratedColumn("currency", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				ContractCost elementData = (ContractCost) itemId;
				return new Label(elementData.getCurrency().getName());

			}
		});

		table.addGeneratedColumn("Action", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				ContractCost elementData = (ContractCost) itemId;

				HorizontalLayout operationLayout = new HorizontalLayout();

				Button BrowseBtn = new Button("Browse");
				operationLayout.addComponent(BrowseBtn);
				BrowseBtn.setStyleName("link");
				BrowseBtn.addClickListener(e -> {
					BrowseContractCostWindow browseContractCostWindow = new BrowseContractCostWindow();
					browseContractCostWindow.initBrowseData(elementData);
					browseContractCostWindow.setWidth("500px");
					UI.getCurrent().addWindow(browseContractCostWindow);
				});

				return operationLayout;
			}
		});

		table.setVisibleColumns("contractResource", "costType", "counterparty", "date", "amount", "currency", "detail",
				"Action");

		// 2017-02-24 BE-67
		// 自定义容器
		otherPanel = new ERPPanel();
		mainLayout.addComponent(otherPanel);
		otherPanel.setHeader("Other Cost");
		otherPanel.setHeight("");
		otherPanel.setPanelHeight("300px");
		otherPanel.setHeader("Contract Reference");

		// 按钮
		Button addContract = new Button("New Cost");
		otherPanel.addHeaderBtns(addContract);
		addContract.addStyleName("erp-btn erp-primary");
		addContract.addClickListener(e -> {
			AddContractCostWindow addContractEventWindow = new AddContractCostWindow(context, CostView.this);
			addContractEventWindow.initNewCost(null);
			addContractEventWindow.setWidth("500px");
			UI.getCurrent().addWindow(addContractEventWindow);
		});
		
		// 表格
		otherTable = new Table();
		otherPanel.addBodyContent(otherTable);
		otherTable.setWidth("100%");
		otherTable.addStyleName("erp-table erp-table-striped erp-mb-10");

		otherContainer = new BeanItemContainer<ContractCost>(ContractCost.class);
		otherTable.setContainerDataSource(otherContainer);

		otherTable.setColumnHeader("contractResource", "Cost Center");
		otherTable.setColumnHeader("costType", "Cost Type");
		otherTable.setColumnHeader("counterparty", "Counterparty");
		otherTable.setColumnHeader("date", "Charge Time");
		otherTable.setColumnHeader("amount", "Amount");
		otherTable.setColumnHeader("currency", "Currency");
		otherTable.setColumnHeader("detail", "Detail");
		otherTable.setColumnHeader("Action", "Action");

		otherTable.addStyleName("components-inside");
		otherTable.setPageLength(3);

		otherTable.addGeneratedColumn("contractResource", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				ContractCost elementData = (ContractCost) itemId;
				if (elementData.getContractresource() != null) {
					return new Label(elementData.getContractresource().getResourceRef());
				} else {
					return new Label(elementData.getContract().getContractId());
				}

			}
		});

		otherTable.addGeneratedColumn("costType", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				ContractCost elementData = (ContractCost) itemId;
				return new Label(elementData.getCostType().getName());

			}
		});

		otherTable.addGeneratedColumn("counterparty", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				ContractCost elementData = (ContractCost) itemId;
				return new Label(elementData.getCompany().getCompanyCode());

			}
		});

		otherTable.addGeneratedColumn("currency", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				ContractCost elementData = (ContractCost) itemId;
				return new Label(elementData.getCurrency().getName());

			}
		});

		otherTable.addGeneratedColumn("Action", new ColumnGenerator() { 
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				ContractCost elementData = (ContractCost) itemId;
				HorizontalLayout operationLayout = new HorizontalLayout();
				Button editButton = new Button("Edit");

				editButton.addClickListener(e -> {
					AddContractCostWindow addContractEventWindow = new AddContractCostWindow(context, CostView.this);
					addContractEventWindow.initEditData(elementData);
					addContractEventWindow.setWidth("500");
					UI.getCurrent().addWindow(addContractEventWindow);
				});
				editButton.setStyleName("link");

				Button BrowseBtn = new Button("Browse");
				BrowseBtn.setStyleName("link");
				BrowseBtn.addClickListener(e -> {
					BrowseContractCostWindow browseContractCostWindow = new BrowseContractCostWindow();
					browseContractCostWindow.initBrowseData(elementData);
					browseContractCostWindow.setWidth("500px");
					UI.getCurrent().addWindow(browseContractCostWindow);
				});
				operationLayout.addComponents(editButton, BrowseBtn);
				return operationLayout;
			}
		});

		otherTable.setVisibleColumns("contractResource", "costType", "counterparty", "date", "amount", "currency", "detail",
				"Action");
		
		initDate();
	}


	public void initDate(){
		ItemGroup group = new ItemGroup();
		group.setId(ItemConstants.GROUP_COMODITY_COST_TYPE);
		container.removeAllItems();
		container.addAll(contractCostService.findByCostTypeItemGroup(group));
		
		group.setId(ItemConstants.GROUP_OTHER_COST_TYPE);
		otherContainer.removeAllItems();
		otherContainer.addAll(contractCostService.findByCostTypeItemGroup(group));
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
