package com.bpt.ui.view.physical.Contract;

import java.text.SimpleDateFormat;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.tepi.filtertable.paged.PagedFilterTable;
import com.bpt.entity.Contract;
import com.bpt.entity.ContractStatus;
import com.bpt.entity.User;
import com.bpt.service.ContractService;
import com.bpt.service.ContractStatusService;
import com.bpt.ui.component.MessageBox;
import com.bpt.ui.view.BaseView;
import com.bpt.ui.view.physical.PhysicalView;
import com.bpt.ui.view.physical.Contract.MainDetail.respondrequest.ContractRequest;
import com.bpt.ui.view.physical.Contract.MainDetail.respondrequest.ContractRespond;
import com.bpt.ui.view.physical.Contract.MainDetail.respondrequest.SearchContractWindow;
import com.bpt.ui.view.physical.Contract.Payment.PaymentDecorator;
import com.bpt.ui.view.physical.Contract.amend.AmendContractEditWindow;
import com.constant.ItemConstants;
import com.constant.StringConstants;
import com.vaadin.data.util.BeanItemContainer;
import com.vaadin.data.util.IndexedContainer;
import com.vaadin.event.ItemClickEvent;
import com.vaadin.event.ItemClickEvent.ItemClickListener;
import com.vaadin.navigator.ViewChangeListener.ViewChangeEvent;
import com.vaadin.server.FontAwesome;
import com.vaadin.server.VaadinSession;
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
import com.vaadin.ui.MenuBar.Command;
import com.vaadin.ui.MenuBar.MenuItem;
import com.vaadin.ui.UI;
import com.vaadin.ui.VerticalLayout;
import com.vaadin.ui.Button.ClickEvent;
import com.vaadin.ui.Button.ClickListener;

@SuppressWarnings("serial")
@UIScope
@SpringView(name = ContractView.CONTRACT_VIEW)
public class ContractView extends CustomComponent implements BaseView {
	public final static String CONTRACT_VIEW = "contractView";

	private BeanItemContainer<ContractRespond> container;

	private ContractService contractService;

	private ContractStatusService contractStatusService;

	private MenuBar status;

	private ApplicationContext context;
	@Autowired
	private ContractRequest contractRequest;
	private ContractRespond contractRespond = new ContractRespond();

	private Button searchBtn;

	public ContractView(@Autowired ApplicationContext context) {
		this.context = context;
		contractService = context.getBean(ContractService.class);
		contractStatusService = context.getBean(ContractStatusService.class);
		contractRequest = context.getBean(ContractRequest.class);
		contractRespond.setCreateBy(getCurrentUser().getId());
		init();
		initEvent();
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

		// 选项
		CssLayout menuBar = buildMenuBar();
		barlayout.addComponent(menuBar);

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

	public void initEvent() {
		searchBtn.addClickListener(e -> {
			SearchContractWindow window = context.getBean(SearchContractWindow.class);
			window.initData(contractRespond);
			UI.getCurrent().addWindow(window);
		});

	}

	private VerticalLayout buildTable() {
		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.setSpacing(true);

		PagedFilterTable<IndexedContainer> pagedFilterTable = buildPagedFilterTable();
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
				if(event.isDoubleClick()){
					ContractRespond contractRespond = (ContractRespond)event.getItemId();
					
					UI.getCurrent().getNavigator().navigateTo(ContractDetail.CONTRACT_DETAIL);
					ContractDetail view = (ContractDetail) UI.getCurrent().getNavigator().getCurrentView();
					view.initData(contractService.findByContractId(contractRespond.getContractRef()));
					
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

		List<ContractRespond> respondOfferList = contractRequest.queryContract(contractRespond);
		container = new BeanItemContainer<ContractRespond>(ContractRespond.class);
		container.addAll(respondOfferList);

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
					BrowContractDetailWindow window = context.getBean(BrowContractDetailWindow.class);
					window.initBrowseData(contractService.findByContractId(contractRespond.getContractRef()));
					window.setWidth("1200px");
					UI.getCurrent().addWindow(window);
				});
				
				if (contractRespond.getStatusId()==ItemConstants.CONTRACT_STATUS_ContractConfirmed||contractRespond.getStatusId()==ItemConstants.CONTRACT_STATUS_ContractSigned
						||contractRespond.getStatusId()==ItemConstants.CONTRACT_STATUS_ContractFulfill){

					Button AmendBtn=new Button("Amend");
					horLayout.addComponent(AmendBtn);
					AmendBtn.addStyleName("link erp-txt-blue");
					AmendBtn.addClickListener(e->{
						AmendContractEditWindow window = context.getBean(AmendContractEditWindow.class);
						
						Contract contract = contractService.findById(contractRespond.getContractId());
						window.initData(contract);
						window.setWidth("1200px");
						UI.getCurrent().addWindow(window);
					});
					
				}
				
				
				if (contractRespond.getStatusId() == ItemConstants.CONTRACT_STATUS_ContractFulfill) {
					// 消息提示框
					MessageBox box = new MessageBox();
					box.setBtnConfirmIcon();
					box.setInfo("Do You Want to Cancel this Cost?");
					box.setYesBtnEvent(new ClickListener() {
						@Override
						public void buttonClick(ClickEvent event) {
							// 保存的提示确认框
							box.close();
							
							
						}
					});
				}
				/*
				 * if (contractRespond.getStatusId()==ItemConstants.
				 * CONTRACT_STATUS_ContractConfirmed||contractRespond.
				 * getStatusId()==ItemConstants.CONTRACT_STATUS_ContractSigned){
				 * 
				 * Button AmendBtn=new Button("Amend");
				 * horLayout.addComponent(AmendBtn);
				 * AmendBtn.addStyleName("link erp-txt-blue");
				 * AmendBtn.addClickListener(e->{ AddAmendContractWindow window
				 * = context.getBean(AddAmendContractWindow.class);
				 * window.setWidth("1200px"); UI.getCurrent().addWindow(window);
				 * });
				 * 
				 * }
				 */
				return horLayout;
			}
		});

		filterTable.setVisibleColumns("contractRef", "statusName", "contractResourceRef", "roleName", "shipName",
				"counterParty", "contractType", "commodity", "quantity", "laycan", "price", "createDate",
				"contractDate", "operationUser", "teamName", "action");

		return filterTable;
	}

	@Override
	public void enter(ViewChangeEvent event) {
		refresh();
	}

	public void refresh() {
		container.removeAllItems();
		container.addAll(contractRequest.queryContract(contractRespond));
	}

	private CssLayout buildMenuBar() {
		// 工具条布局
		CssLayout mainLayout = new CssLayout();
		mainLayout.setWidth("100%");

		status = new MenuBar();
		status.addStyleName("erp-menubar");
		mainLayout.addComponent(status);
		List<ContractStatus> contractStatusList = contractStatusService.findStatusName("Contract");
		for (ContractStatus contractStatus : contractStatusList) {
			String newName = contractStatus.getStatusName().substring(9);
			status.addItem(newName, new SearchCommand(contractStatus)).setCheckable(true);
		}

		searchBtn = new Button("Set Condition");
		searchBtn.setIcon(FontAwesome.SEARCH);
		searchBtn.addStyleName("erp-btn erp-primary erp-pull-right");
		mainLayout.addComponent(searchBtn);

		return mainLayout;
	}

	class SearchCommand implements Command {

		private ContractStatus contractStatus;

		public SearchCommand(ContractStatus contractStatus) {
			this.contractStatus = contractStatus;
		}

		@Override
		public void menuSelected(MenuItem selectedItem) {
			updateData(contractStatus);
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

	public void updateData(ContractStatus contractStatus) {
		// 将被选中的菜单
		MenuItem selectedItem = null;
		List<MenuItem> items = status.getItems();
		// 遍历菜单，设置默认状态，找出要被选择的菜单
		for (MenuItem item : items) {
			if (item.getText().equals(contractStatus.getStatusName().substring(9))) {
				selectedItem = item;
			}
			item.setChecked(false);
		}
		if (contractStatus.getStatusName().equals(contractRespond.getStatusName())) {
			selectedItem.setChecked(false);
			container.removeAllItems();
			contractRespond.setStatusName(null);
		} else {
			selectedItem.setChecked(true);
			container.removeAllItems();
			contractRespond.setStatusName(contractStatus.getStatusName());
		}
		container.addAll(contractRequest.queryContract(contractRespond));
	}

	public void search(ContractRespond contractRespond) {
		container.removeAllItems();
		container.addAll(contractRequest.queryContract(contractRespond));
	}

}
