package com.bpt.ui.view.physical.Contract.amend;

import java.text.SimpleDateFormat;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.tepi.filtertable.paged.PagedFilterTable;

import com.bpt.entity.Contract;
import com.bpt.service.ContractAmendService;
import com.bpt.ui.view.BaseView;
import com.bpt.ui.view.physical.PhysicalView;
import com.bpt.ui.view.physical.Contract.MainDetail.respondrequest.ContractRespond;
import com.bpt.ui.view.physical.Contract.Payment.PaymentDecorator;
import com.bpt.ui.view.physical.Contract.amend.search.ContractAmendRequest;
import com.constant.StringConstants;
import com.vaadin.data.util.BeanItemContainer;
import com.vaadin.data.util.IndexedContainer;
import com.vaadin.event.ItemClickEvent;
import com.vaadin.event.ItemClickEvent.ItemClickListener;
import com.vaadin.navigator.ViewChangeListener.ViewChangeEvent;
import com.vaadin.server.FontAwesome;
import com.vaadin.spring.annotation.SpringView;
import com.vaadin.spring.annotation.UIScope;
import com.vaadin.ui.Button;
import com.vaadin.ui.CssLayout;
import com.vaadin.ui.CustomComponent;
import com.vaadin.ui.CustomTable;
import com.vaadin.ui.CustomTable.ColumnGenerator;
import com.vaadin.ui.CustomTable.RowHeaderMode;
import com.vaadin.ui.HorizontalLayout;
import com.vaadin.ui.Label;
import com.vaadin.ui.MenuBar;
import com.vaadin.ui.UI;
import com.vaadin.ui.VerticalLayout;

@SuppressWarnings("serial")
@UIScope
@SpringView(name = AmendContractWindow.AMENDCONTRACT_VIEW)
public class AmendContractWindow extends CustomComponent implements BaseView {
	public final static String AMENDCONTRACT_VIEW = "AmendContractWindow";

	private BeanItemContainer<ContractRespond> container;

	private ContractAmendService contractService;

	private ApplicationContext context;

	private ContractAmendRequest contractRequest;
	private int contractId;

	private PagedFilterTable<IndexedContainer> pagedFilterTable;

	public AmendContractWindow(@Autowired ApplicationContext context) {
		this.context = context;
		contractService = context.getBean(ContractAmendService.class);
		contractRequest = context.getBean(ContractAmendRequest.class);
		
		init();
	}

	public void init() {
		setSizeFull();
		// 主布局
		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.addStyleName("erp-box-block");
		mainLayout.setSizeFull();
		mainLayout.setSpacing(true);

		// 工具条布局
		CssLayout barlayout = new CssLayout();
		barlayout.setWidth("100%");
		mainLayout.addComponent(barlayout);

		// 表格数据布局
		VerticalLayout contentLayout = new VerticalLayout();
		contentLayout.setSpacing(true);
		contentLayout.setSizeFull();
		mainLayout.addComponent(contentLayout);
		mainLayout.setExpandRatio(contentLayout, 1f);

		// 数据表
		VerticalLayout table = buildTable();
		table.setSizeFull();
		contentLayout.addComponent(table);
		contentLayout.setExpandRatio(table, 1.0f);

		setSizeFull();
		setCompositionRoot(mainLayout);
	}

	private VerticalLayout buildTable() {
		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.setSpacing(true);

		pagedFilterTable = buildPagedFilterTable();
		mainLayout.addComponent(pagedFilterTable);

		return mainLayout;
	}

	private PagedFilterTable<IndexedContainer> buildPagedFilterTable() {
		PagedFilterTable<IndexedContainer> filterTable = new PagedFilterTable<IndexedContainer>();
		filterTable.setSizeFull();
		filterTable.setFilterBarVisible(true);
		filterTable.addStyleName("erp-table erp-table-striped");

		filterTable.addItemClickListener(new ItemClickListener() {

			@Override
			public void itemClick(ItemClickEvent event) {
				if (event.isDoubleClick()) {
					ContractRespond contractRespond = (ContractRespond) event.getItemId();

					AmendContractDetailWindow window = context.getBean(AmendContractDetailWindow.class);
					window.initBrowseData(contractService.findOne(contractRespond.getContractId()));
					window.setWidth("1200px");
					UI.getCurrent().addWindow(window);

				}

			}
		});

		filterTable.setSelectable(true);
		filterTable.setImmediate(true);
		filterTable.setMultiSelect(true);

		filterTable.setRowHeaderMode(RowHeaderMode.INDEX);
		filterTable.setColumnReorderingAllowed(true);
		filterTable.setColumnCollapsingAllowed(true);
		filterTable.setFilterDecorator(new PaymentDecorator());

		container = new BeanItemContainer<ContractRespond>(ContractRespond.class);

		filterTable.setPageLength(container.size());
		filterTable.setContainerDataSource(container);

		filterTable.setColumnHeader("contractRef", StringConstants.CONTRACT_REF);
		filterTable.setColumnHeader("statusName", StringConstants.Contract_Status);
		filterTable.setColumnHeader("statusId", StringConstants.Contract_Status_id);
		filterTable.setColumnHeader("contractResourceRef", StringConstants.RESOURCE_REF);
		filterTable.setColumnHeader("roleName", StringConstants.Contract_Role);
		filterTable.setColumnHeader("shipName", StringConstants.NAMEA_OF_VESSEL);
		filterTable.setColumnHeader("counterParty", StringConstants.COUNTER_PARTY);
		filterTable.setColumnHeader("contractType", StringConstants.Contract_Type);
		filterTable.setColumnHeader("commodity", StringConstants.COMMODITY);
		filterTable.setColumnHeader("commodityNameCn", StringConstants.Commodity_CN);
		filterTable.setColumnHeader("quantity", StringConstants.QUANTITY);
		filterTable.setColumnHeader("laycan", StringConstants.LAYCAN);
		filterTable.setColumnHeader("price", StringConstants.PRICE);
		filterTable.setColumnHeader("createDate", StringConstants.CREATE_DATE);
		filterTable.setColumnHeader("contractDate", StringConstants.Contract_Date);
		filterTable.setColumnHeader("operationUser", StringConstants.OPERATION_USER);
		filterTable.setColumnHeader("teamName", StringConstants.TEAM_NAME);
		filterTable.setColumnHeader("action", StringConstants.ACTION);

		filterTable.addGeneratedColumn("contractRef", new ColumnGenerator() {
			@Override
			public Object generateCell(CustomTable source, Object itemId, Object columnId) {
				ContractRespond contractRespond = (ContractRespond) itemId;
				HorizontalLayout btnLayout = new HorizontalLayout();
				Button btn = new Button(contractRespond.getContractRef());
				btn.addStyleName("link erp-txt-blue");
				btnLayout.addComponent(btn);
				btn.addClickListener(e -> {
					AmendContractDetailWindow window = context.getBean(AmendContractDetailWindow.class);
					window.initBrowseData(contractService.findOne(contractRespond.getContractId()));
					window.setWidth("1200px");
					UI.getCurrent().addWindow(window);
				});

				return btnLayout;
			}
		});

		filterTable.addGeneratedColumn("createDate", new ColumnGenerator() {

			@Override
			public Object generateCell(CustomTable source, Object itemId, Object columnId) {
				ContractRespond contractRespond = (ContractRespond) itemId;
				SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
				if (contractRespond.getCreateDate() == null)
					return new Label();
				else
					return new Label(sdf.format(contractRespond.getCreateDate()));
			}
		});

		filterTable.addGeneratedColumn("contractDate", new ColumnGenerator() {

			@Override
			public Object generateCell(CustomTable source, Object itemId, Object columnId) {
				ContractRespond contractRespond = (ContractRespond) itemId;
				SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
				if (contractRespond.getContractDate() == null)
					return new Label();
				else
					return new Label(sdf.format(contractRespond.getContractDate()));
			}
		});

		filterTable.addGeneratedColumn("laycan", new ColumnGenerator() {

			@Override
			public Object generateCell(CustomTable source, Object itemId, Object columnId) {
				ContractRespond contractRespond = (ContractRespond) itemId;
				// SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
				if (contractRespond.getLaycan() == null)
					return new Label();
				else
					return new Label(contractRespond.getLaycan().toString());
			}
		});

		filterTable.addGeneratedColumn("action", new ColumnGenerator() {

			@Override
			public Object generateCell(CustomTable source, Object itemId, Object columnId) {
				ContractRespond contractRespond = (ContractRespond) itemId;
				HorizontalLayout horLayout = new HorizontalLayout();

				Button BrowseBtn = new Button("Browse");
				horLayout.addComponent(BrowseBtn);
				BrowseBtn.addStyleName("link erp-txt-blue");
				BrowseBtn.addClickListener(e -> {
					AmendContractDetailWindow window = context.getBean(AmendContractDetailWindow.class);
					window.initBrowseData(contractService.findOne(contractRespond.getContractId()));
					window.setWidth("1200px");
					UI.getCurrent().addWindow(window);
				});

				return horLayout;
			}
		});

		filterTable.setVisibleColumns("contractRef", "statusName", "contractResourceRef", "roleName", "shipName",
				"counterParty", "contractType", "commodity", "commodityNameCn", "quantity", "laycan", "price",
				"createDate", "contractDate", "operationUser", "teamName", "action");

		return filterTable;
	}

	public void initData(Contract contract) {
		contractId = contract.getId();
		
		refresh();
	}

	@Override
	public void enter(ViewChangeEvent event) {
		refresh();
	}

	public void refresh() {
		container.removeAllItems();
		container.addAll(contractRequest.queryContract(contractId));
		pagedFilterTable.setPageLength(container.size());
	}


	@Override
	public String getPathName() {
		return "Contract Book";
	}

	@Override
	public FontAwesome getPathIcon() {
		return FontAwesome.FILE_WORD_O;
	}

	@Override
	public String getViewName() {
		return AMENDCONTRACT_VIEW;
	}

	@Override
	public String getParentViewName() {
		return PhysicalView.PHYSICAL_VIEW;
	}

	public void search(ContractRespond contractRespond) {
		container.removeAllItems();
		container.addAll(contractRequest.queryContract(contractRespond.getContractId()));
		pagedFilterTable.setPageLength(container.size());
	}

}