package com.bpt.ui.view.physical.Contract;

import java.util.List;


import org.activiti.engine.TaskService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import com.bpt.entity.Contract;
import com.bpt.entity.ContractStatus;
import com.bpt.entity.User;
import com.bpt.service.ContractService;
import com.bpt.service.ContractStatusService;
import com.bpt.ui.view.BaseView;
import com.bpt.ui.view.physical.PhysicalView;
import com.bpt.ui.view.physical.Contract.MainDetail.ContractDetailAddView;
import com.vaadin.data.util.BeanItemContainer;
import com.vaadin.navigator.ViewChangeListener.ViewChangeEvent;
import com.vaadin.server.FontAwesome;
import com.vaadin.server.VaadinSession;
import com.vaadin.spring.annotation.SpringView;
import com.vaadin.spring.annotation.UIScope;
import com.vaadin.ui.Button;
import com.vaadin.ui.CssLayout;
import com.vaadin.ui.CustomComponent;
import com.vaadin.ui.HorizontalLayout;
import com.vaadin.ui.Label;
import com.vaadin.ui.MenuBar;
import com.vaadin.ui.MenuBar.Command;
import com.vaadin.ui.MenuBar.MenuItem;
import com.vaadin.ui.Table;
import com.vaadin.ui.UI;
import com.vaadin.ui.VerticalLayout;
import com.vaadin.ui.Table.ColumnGenerator;

@SuppressWarnings("serial")
@UIScope
@SpringView(name = ContractView.CONTRACT_VIEW)
public class ContractView extends CustomComponent implements BaseView {
	public final static String CONTRACT_VIEW = "contractView";

	private BeanItemContainer<Contract> container;

	private ContractService contractService;

	private ContractStatusService contractStatusService;
	
	@Autowired
	private TaskService taskService;
	
	private MenuBar status;
	
	private ApplicationContext context;

	public ContractView(@Autowired ApplicationContext context) {
		this.context = context;
		contractService = context.getBean(ContractService.class);
		contractStatusService = context.getBean(ContractStatusService.class);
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
		
		//添加
		Button addContract = new Button("New Contract");
		addContract.setIcon(FontAwesome.PLUS);
		addContract.addStyleName("erp-btn erp-primary erp-pull-right");
		addContract.addClickListener(e -> {
			UI.getCurrent().getNavigator().navigateTo(ContractDetailAddView.CONTRACT_ADD);
			// ContractDetailAddView view = (ContractDetailAddView)
			// UI.getCurrent().getNavigator().getCurrentView();
		});
		barlayout.addComponent(addContract);
		
		//表格数据布局
		VerticalLayout contentLayout = new VerticalLayout();
		contentLayout.setSpacing(true);
		contentLayout.setSizeFull();
		mainLayout.addComponent(contentLayout);
		mainLayout.setExpandRatio(contentLayout,1f);
		
		//数据表
		Table table = buildTable();
		table.setSizeFull();
		//table.setPageLength(18);
		contentLayout.addComponent(table);
		contentLayout.setExpandRatio(table,1f);
		
		

		setSizeFull();
		setCompositionRoot(mainLayout);

	}

	private Table buildTable() {

		Table table = new Table();

		container = new BeanItemContainer<Contract>(Contract.class);
		table.setContainerDataSource(container);
		//表格样式
		table.addStyleName("erp-table erp-table-striped");

		// Allow selecting items from the table.
		table.setSelectable(true);

		table.setColumnHeader("contractRef", "Ref #");
		table.setColumnHeader("contractDate", "Ctr Date");
		table.setColumnHeader("status", "Status");
		table.setColumnHeader("role", "Buy/Sell");
		table.setColumnHeader("counterparty", "CounterParty");
		table.setColumnHeader("trader", "Trader");
		table.setColumnHeader("action", "Action");

		table.addGeneratedColumn("contractRef", new ColumnGenerator() { // or
																		// instead
																		// of
																		// "Action"
																		// you
																		// can
																		// add
			@Override
			// ""
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				Contract elementData = (Contract) itemId;
				HorizontalLayout operationLayout = new HorizontalLayout();
				Button editButton = new Button(elementData.getContractId());

				editButton.addClickListener(e -> {
					UI.getCurrent().getNavigator().navigateTo(ContractDetail.CONTRACT_DETAIL);
					ContractDetail view = (ContractDetail) UI.getCurrent().getNavigator().getCurrentView();
					view.initData(elementData);
				});

				editButton.addStyleName("link erp-txt-blue");
				operationLayout.addComponents(editButton);
				return operationLayout;
			}
		});

		table.addGeneratedColumn("status", new ColumnGenerator() { 
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				Contract elementData = (Contract) itemId;
				if (elementData.getStatusId() != null) {
					return new Label(elementData.getStatusId().getStatusName());
				} else
					return new Label();
			}
		});

		table.addGeneratedColumn("role", new ColumnGenerator() { // or instead of "Action" you can add ""
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				Contract elementData = (Contract) itemId;
				String roleName = "";
				if(elementData.getRoleId().getName().equals("Buyer")){
					roleName="Buy";
				}else if(elementData.getRoleId().getName().equals("Seller")){
					roleName="Sell";
				}
				return new Label(roleName);
			}
		});

		table.addGeneratedColumn("counterparty", new ColumnGenerator() { 
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				Contract elementData = (Contract) itemId;
				if (elementData.getCounterpartyId() != null) {
					return new Label(elementData.getCounterpartyId().getCompanyCode());
				} else
					return new Label();
			}
		});

		table.addGeneratedColumn("trader", new ColumnGenerator() { 
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				Contract elementData = (Contract) itemId;
				if (elementData.getTraderId() != null) {
					return new Label(elementData.getTraderId().getUserid());
				} else
					return new Label();
			}
		});
		
		table.addGeneratedColumn("action", new  ColumnGenerator() {
			
			@Override
			public Object generateCell(Table source, Object itemId, Object columnId){
				Contract elementData = (Contract)itemId;
				
				HorizontalLayout horLayout=new HorizontalLayout();	
				
				Button BrowseBtn=new Button("Browse");
				horLayout.addComponent(BrowseBtn);
				BrowseBtn.addStyleName("link erp-txt-blue");
				BrowseBtn.addClickListener(e->{
					BrowContractDetailWindow window = context.getBean(BrowContractDetailWindow.class);
					window.initBrowseData(elementData);
					window.setWidth("1200");
					UI.getCurrent().addWindow(window);

				});
				
				return horLayout;
			}
		});
		
		

		table.setVisibleColumns("contractRef", "contractDate", "status", "role", "counterparty", "trader","action");

		//List<Task> tasklist = taskService.createTaskQuery().taskCandidateOrAssigned(getCurrentUser().getUserid()).processVariableValueEquals("eventType","Contract").orderByTaskId().list();
			
				 
		container.addAll(contractService.findByStatusId("Contract"));
		return table;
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
		selectedItem.setChecked(true);
		
		container.removeAllItems();
		container.addAll(contractService.findByStatusId(contractStatus));
	}

}
