package com.bpt.ui.view.physical.Contract;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Vector;

import org.activiti.engine.TaskService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.tepi.filtertable.paged.PagedFilterControlConfig;
import org.tepi.filtertable.paged.PagedFilterTable;

import com.bpt.entity.Contract;
import com.bpt.entity.ContractStatus;
import com.bpt.entity.Contractresource;
import com.bpt.entity.User;
import com.bpt.service.ContractService;
import com.bpt.service.ContractStatusService;
import com.bpt.ui.view.BaseView;
import com.bpt.ui.view.physical.PhysicalView;
import com.bpt.ui.view.physical.Contract.MainDetail.ContractDetailAddView;
import com.bpt.ui.view.physical.Contract.MainDetail.respondrequest.ContractRequest;
import com.bpt.ui.view.physical.Contract.MainDetail.respondrequest.ContractRespond;
import com.bpt.ui.view.physical.Contract.MainDetail.respondrequest.SearchContractWindow;
import com.bpt.ui.view.physical.intention.IntentionDetail;
import com.bpt.ui.view.physical.intention.queryrespond.OfferRespond;
import com.bpt.ui.view.report.OperationFilterDecorator;
import com.bpt.ui.view.report.OperationFilterGenerator;
import com.vaadin.data.util.BeanItemContainer;
import com.vaadin.data.util.IndexedContainer;
import com.vaadin.navigator.ViewChangeListener.ViewChangeEvent;
import com.vaadin.server.FontAwesome;
import com.vaadin.server.VaadinSession;
import com.vaadin.spring.annotation.SpringView;
import com.vaadin.spring.annotation.UIScope;
import com.vaadin.ui.Alignment;
import com.vaadin.ui.Button;
import com.vaadin.ui.CssLayout;
import com.vaadin.ui.CustomComponent;
import com.vaadin.ui.CustomTable;
import com.vaadin.ui.HorizontalLayout;
import com.vaadin.ui.Label;
import com.vaadin.ui.MenuBar;
import com.vaadin.ui.MenuBar.Command;
import com.vaadin.ui.MenuBar.MenuItem;
import com.vaadin.ui.Table;
import com.vaadin.ui.UI;
import com.vaadin.ui.VerticalLayout;
import com.vaadin.ui.CustomTable.ColumnGenerator;
import com.vaadin.ui.CustomTable.RowHeaderMode;


@SuppressWarnings("serial")
@UIScope
@SpringView(name = ContractView.CONTRACT_VIEW)
public class ContractView extends CustomComponent implements BaseView {
	public final static String CONTRACT_VIEW = "contractView";

	private BeanItemContainer<ContractRespond> container;

	private ContractService contractService;

	private ContractStatusService contractStatusService;
	
	@Autowired
	private TaskService taskService;
	
	private MenuBar status;
	
	private ApplicationContext context;
	@Autowired
	private ContractRequest contractRequest ;
	private ContractRespond  contractRespond;
	
	private Button searchBtn;
	
	
	public ContractView(@Autowired ApplicationContext context) {
		this.context = context;
		contractService = context.getBean(ContractService.class);
		contractStatusService = context.getBean(ContractStatusService.class);
		contractRequest=context.getBean(ContractRequest.class);
		contractRespond=new ContractRespond();
		init();
	}

	public void init() {
		// 主布局
		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.addStyleName("erp-box-block");
		mainLayout.setSizeFull();
		mainLayout.setSpacing(true);
		setCompositionRoot(mainLayout);
		
		//工具条布局
		CssLayout barlayout = new CssLayout();
		barlayout.setWidth("100%");
		mainLayout.addComponent(barlayout);
		
		//选项
		MenuBar menuBar = buildMenuBar();
		barlayout.addComponent(menuBar);
		
		//水瓶布局放置搜索按钮和新增按钮
		HorizontalLayout btnLayout=new HorizontalLayout();
		btnLayout.setWidth("100%");
		searchBtn=new Button("Search By Condition");
		searchBtn.addStyleName("erp-btn erp-primary");
		btnLayout.addComponent(searchBtn);
		btnLayout.setComponentAlignment(searchBtn, Alignment.BOTTOM_LEFT);
		
		searchBtn.addClickListener(e->{
			SearchContractWindow window=context.getBean(SearchContractWindow.class);
			window.initData(contractRespond);
			UI.getCurrent().addWindow(window);
		});
		
		//添加
		Button addContract = new Button("New Contract");
		addContract.setIcon(FontAwesome.PLUS);
		addContract.addStyleName("erp-btn erp-primary");
		btnLayout.addComponent(addContract);
		btnLayout.setComponentAlignment(addContract, Alignment.BOTTOM_RIGHT);
		addContract.addClickListener(e -> {
			UI.getCurrent().getNavigator().navigateTo(ContractDetailAddView.CONTRACT_ADD);
			// ContractDetailAddView view = (ContractDetailAddView)
			// UI.getCurrent().getNavigator().getCurrentView();
		});
		mainLayout.addComponent(btnLayout);
		
		//表格数据布局
		VerticalLayout contentLayout = new VerticalLayout();
		contentLayout.setSpacing(true);
		contentLayout.setSizeFull();
		mainLayout.addComponent(contentLayout);
		mainLayout.setExpandRatio(contentLayout,1f);
	
		//数据表
		VerticalLayout tableLayout = buildTable();

		contentLayout.addComponent(tableLayout);
		contentLayout.setExpandRatio(tableLayout,1f);

		setSizeFull();
		setCompositionRoot(mainLayout);
	}

	private VerticalLayout buildTable() {
		VerticalLayout mainLayout = new VerticalLayout();
		PagedFilterTable<IndexedContainer> pagedFilterTable = buildPagedFilterTable();
		mainLayout.addComponent(pagedFilterTable);
		List<Integer> pageLengths = new ArrayList<Integer>();
        pageLengths.add(5);
        pageLengths.add(10);
        pageLengths.add(15);
        PagedFilterControlConfig tableconfig= new PagedFilterControlConfig();
        tableconfig.setPageLengthsAndCaptions(pageLengths);
		mainLayout.addComponent(pagedFilterTable.createControls(tableconfig));
		return mainLayout;
	}

	private PagedFilterTable<IndexedContainer> buildPagedFilterTable() {
		PagedFilterTable<IndexedContainer> filterTable = new PagedFilterTable<IndexedContainer>();
		filterTable.addStyleName("erp-table erp-table-striped");
		filterTable.setPageLength(10);
		filterTable.setWidth("100%");

		filterTable.setFilterDecorator(new OperationFilterDecorator());
		filterTable.setFilterGenerator(new OperationFilterGenerator());

		// 控制过滤框是否显示
		filterTable.setFilterBarVisible(true);

		filterTable.setRowHeaderMode(RowHeaderMode.INDEX);

		filterTable.setColumnCollapsingAllowed(true);

		filterTable.setColumnReorderingAllowed(true);
		List<ContractRespond> respondOfferList = contractRequest.queryContract(null);
		container = new BeanItemContainer<ContractRespond>(ContractRespond.class);
		container.addAll(respondOfferList);
		filterTable.setContainerDataSource(container);

		filterTable.setColumnHeader("contractRef", "Ctr NO.");
		filterTable.setColumnHeader("statusName", "Contract Status");
		filterTable.setColumnHeader("contractResourceRef", "Contract Resource Ref");
		filterTable.setColumnHeader("roleName", "Contract Role");
		filterTable.setColumnHeader("shipName", "Name of vessel");
		filterTable.setColumnHeader("counterParty", "Counterparty");
		filterTable.setColumnHeader("contractType", "Ctr Type");
		filterTable.setColumnHeader("commodity", "Commodity");
		filterTable.setColumnHeader("quantity", "Quantity");
		filterTable.setColumnHeader("laycan", "Laycan");
		filterTable.setColumnHeader("price", "Price");		
		filterTable.setColumnHeader("createDate", "Create Date");
		filterTable.setColumnHeader("contractDate", "Conract Date");
		filterTable.setColumnHeader("operationUser", "OperatorUser");
		filterTable.setColumnHeader("teamName", "Team Name");
		filterTable.setColumnHeader("action", "Action");
		
		filterTable.addGeneratedColumn("contractRef", new ColumnGenerator() {			
			@Override
			public Object generateCell(CustomTable source, Object itemId, Object columnId) {
				ContractRespond contractRespond =(ContractRespond) itemId;
				  HorizontalLayout btnLayout=new HorizontalLayout();
					Button btn=	new Button(contractRespond.getContractRef());
					btn.addStyleName("link erp-txt-blue");
					btnLayout.addComponent(btn);
					btn.addClickListener(e->{
						UI.getCurrent().getNavigator().navigateTo(ContractDetail.CONTRACT_DETAIL);
						ContractDetail view = (ContractDetail) UI.getCurrent().getNavigator().getCurrentView();						
						view.initData(contractService.findByContractId(contractRespond.getContractRef()));
					});
					
				return btnLayout;
			}
		});
		
		filterTable.addGeneratedColumn("createDate", new ColumnGenerator() {
			
			@Override
			public Object generateCell(CustomTable source, Object itemId, Object columnId) {
				ContractRespond contractRespond =(ContractRespond) itemId;
				SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
				if(contractRespond.getCreateDate()==null)
					return   new Label();
				else						
				   return   new Label(sdf.format(contractRespond.getCreateDate()));
			}
		});
		
		filterTable.addGeneratedColumn("contractDate", new ColumnGenerator() {
			
			@Override
			public Object generateCell(CustomTable source, Object itemId, Object columnId) {
				ContractRespond contractRespond =(ContractRespond) itemId;
				SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
				if(contractRespond.getContractDate()==null)
					return   new Label();
				else						
				   return   new Label(sdf.format(contractRespond.getContractDate()));
			}
		});
		
		filterTable.addGeneratedColumn("laycan", new ColumnGenerator() {
			
			@Override
			public Object generateCell(CustomTable source, Object itemId, Object columnId) {
				ContractRespond contractRespond =(ContractRespond) itemId;
				//SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
				if(contractRespond.getLaycan()==null)
					return   new Label();
				else						
				   return   new Label(contractRespond.getLaycan().toString());
			}
		});
		
		filterTable.addGeneratedColumn("action", new ColumnGenerator() {
			
			@Override
			public Object generateCell(CustomTable source, Object itemId, Object columnId) {
				ContractRespond contractRespond =(ContractRespond) itemId;
				HorizontalLayout horLayout=new HorizontalLayout();	
				
				Button BrowseBtn=new Button("Browse");
				horLayout.addComponent(BrowseBtn);
				BrowseBtn.addStyleName("link erp-txt-blue");
				BrowseBtn.addClickListener(e->{
					BrowContractDetailWindow window = context.getBean(BrowContractDetailWindow.class);
					window.initBrowseData(contractService.findByContractId(contractRespond.getContractRef()));
					window.setWidth("1200px");
					UI.getCurrent().addWindow(window);
				});				
				return horLayout;
			}
		});
		
		filterTable.setVisibleColumns("contractRef", "statusName", "contractResourceRef","roleName", "shipName",
				"counterParty", "contractType", "commodity", "quantity", "laycan","price",
				"createDate","contractDate","operationUser","teamName","action");
		
		filterTable.setPageLength(10);

		return filterTable;
	}

	@Override
	public void enter(ViewChangeEvent event) {
		init();
	}
	
	public void refresh(){
		init();
	}

	private MenuBar buildMenuBar() {

		status = new MenuBar();
		status.addStyleName("erp-menubar");
		List<ContractStatus> contractStatusList = contractStatusService.findStatusName("Contract");
		for (ContractStatus contractStatus : contractStatusList) {
			status.addItem(contractStatus.getStatusName(), new SearchCommand(contractStatus)).setCheckable(true);
		}
		return status;

	}

	class SearchCommand implements Command {

		private ContractStatus contractStatus;

		public SearchCommand(ContractStatus contractStatus) {
			this.contractStatus = contractStatus;
		}

		@Override
		public void menuSelected(MenuItem selectedItem) {
			updateData( contractStatus);
		}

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
		return CONTRACT_VIEW;
	}

	@Override
	public String getParentViewName() {
		return PhysicalView.PHYSICAL_VIEW;
	}

	private User getCurrentUser() {
		return (User) VaadinSession.getCurrent().getAttribute(User.class.getName());
	}
	
	
	public void updateData(ContractStatus contractStatus){
		//将被选中的菜单
		MenuItem selectedItem = null;
		List<MenuItem> items = status.getItems();
		//遍历菜单，设置默认状态，找出要被选择的菜单
		for(MenuItem item:items){
			if(item.getText().equals(contractStatus.getStatusName())){
				selectedItem = item;
			}			
			item.setChecked(false);
		}
		if(contractStatus.getStatusName().equals(contractRespond.getStatusName())){
			selectedItem.setChecked(false);
			container.removeAllItems();
			contractRespond.setStatusName(null);
		}else{
			selectedItem.setChecked(true);
			container.removeAllItems();
			contractRespond.setStatusName(contractStatus.getStatusName());
		}
		container.addAll(contractRequest.queryContract(contractRespond));
	}
	
	public void search(ContractRespond  contractRespond){
		container.removeAllItems();
		container.addAll(contractRequest.queryContract(contractRespond));

	}

}
