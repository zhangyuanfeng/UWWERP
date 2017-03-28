package com.bpt.ui.view.physical.Contract.Invoice;

import java.util.List;

import javax.annotation.PostConstruct;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;

import com.bpt.entity.ContractInvoice;
import com.bpt.entity.Item;
import com.bpt.service.ContractInvoiceService;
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
import com.vaadin.ui.MenuBar.Command;
import com.vaadin.ui.MenuBar.MenuItem;
import com.vaadin.ui.Table;
import com.vaadin.ui.VerticalLayout;
import com.vaadin.ui.Table.ColumnGenerator;
import com.vaadin.ui.UI;

@SuppressWarnings("serial")
@UIScope
@SpringView(name = InvoiceView.INVOICE_VIEW)
public class InvoiceView extends CustomComponent implements BaseView, InvoiceRefresh {

	public final static String INVOICE_VIEW = "InvoiceView";
	private Table table;
	@Autowired
	private ContractInvoiceService contractInvoiceService;
	private BeanItemContainer<ContractInvoice> container;
	private AddContractInvoiceWindow addContractInvoiceWindow;
	private Button addContract;
	@Autowired
	private ApplicationContext context;
	
	private MenuBar status;
	@Autowired
	private ItemService itemService;
	
	@Override
	public void enter(ViewChangeEvent event) {
		initData();
	}

	@PostConstruct
	private void init() {
		initUI();
		initData();
		initEvent();
	}

	private void initData() {
		container.removeAllItems();
		container.addAll(contractInvoiceService.findAll());

	}
	
	private void initUI() {
		// 主布局
		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.addStyleName("erp-box-block");
		mainLayout.setSizeFull();
		mainLayout.setSpacing(true);
		
		//工具条布局
		CssLayout barlayout = new CssLayout();
		barlayout.setWidth("100%");
		mainLayout.addComponent(barlayout);
		
		//选项
		MenuBar menuBar = buildMenuBar();
		barlayout.addComponent(menuBar);
		
		//按钮
		addContract = new Button("New Invoice");
		addContract.setIcon(FontAwesome.PLUS);
		addContract.addStyleName("erp-btn erp-primary erp-pull-right");
		barlayout.addComponent(addContract);

		//表格
		table = new Table();
		table.setSizeFull();
		table.addStyleName("erp-table erp-table-striped");
		container = new BeanItemContainer<ContractInvoice>(ContractInvoice.class);
		table.setContainerDataSource(container);
		table.setColumnHeader("invoiceRef", "Invoice Ref");
		table.setColumnHeader("invoiceType", "Invoice Type");
		table.setColumnHeader("counterParty", "Counterparty");
		table.setColumnHeader("amount", "Amount");
		table.setColumnHeader("currency", "Currency");
		table.setColumnHeader("status", "Status");
		table.setColumnHeader("createDate", "Invoice Date");
		table.setColumnHeader("detail", "Detail");
		table.setColumnHeader("Action", "Action");

		table.addGeneratedColumn("invoiceType", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				ContractInvoice elementData = (ContractInvoice) itemId;
				if (elementData.getInvoiceType() != null) {
					return new Label(elementData.getInvoiceType().getName());
				} else {
					return new Label();
				}

			}
		});

		table.addGeneratedColumn("counterParty", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				ContractInvoice elementData = (ContractInvoice) itemId;
				if (elementData.getCounterpartyId() != null) {
					return new Label(elementData.getCounterpartyId().getCompanyName());
				} else {
					return new Label();
				}

			}
		});

		table.addGeneratedColumn("currency", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				ContractInvoice elementData = (ContractInvoice) itemId;
				if (elementData.getCurrency() != null) {
					return new Label(elementData.getCurrency().getName());
				} else {
					return new Label();
				}

			}
		});

		table.addGeneratedColumn("status", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				ContractInvoice elementData = (ContractInvoice) itemId;
				if(elementData.getInvoiceStatusId()==null)
					return null;
				return new Label(elementData.getInvoiceStatusId().getName());

			}
		});

		table.addGeneratedColumn("Action", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				ContractInvoice elementData = (ContractInvoice) itemId;
				HorizontalLayout operationLayout = new HorizontalLayout();
				if(elementData.getInvoiceStatusId().getId() == ItemConstants.ITEM_INVOICE_DRAFT){
					Button editButton = new Button("Edit");
					editButton.addClickListener(e -> {
						addContractInvoiceWindow = new AddContractInvoiceWindow(context, InvoiceView.this);
						addContractInvoiceWindow.initEditData(elementData);
						addContractInvoiceWindow.setContract(null);
						addContractInvoiceWindow.setWidth("1500");
						UI.getCurrent().addWindow(addContractInvoiceWindow);
					});
					editButton.addStyleName("link erp-txt-blue");
					operationLayout.addComponents(editButton);
				}
				
				Button editButton = new Button("Browse");
				editButton.addClickListener(e -> {
					ViewContractInvoiceWindow viewContractInvoiceWindow = new ViewContractInvoiceWindow(context, InvoiceView.this);
					viewContractInvoiceWindow.initEditData(elementData);
					viewContractInvoiceWindow.setWidth("1500");
					UI.getCurrent().addWindow(viewContractInvoiceWindow);
				});
				editButton.addStyleName("link erp-txt-blue");
				operationLayout.addComponents(editButton);

				if(elementData.getInvoiceStatusId().getId() == ItemConstants.ITEM_INVOICE_APPROVED){
					Button completeButton = new Button("Complete");
					completeButton.addClickListener(e -> {
						CompleteInvoiceWindow viewContractInvoiceWindow = new CompleteInvoiceWindow(context, InvoiceView.this);
						viewContractInvoiceWindow.initEditData(elementData);
						viewContractInvoiceWindow.setWidth("1500");
						UI.getCurrent().addWindow(viewContractInvoiceWindow);
					});
					
					editButton.addStyleName("link erp-txt-blue");
					operationLayout.addComponents(completeButton);
				}
				
				
				return operationLayout;
			}
		});

		table.setVisibleColumns("invoiceRef", "invoiceType", "counterParty", "amount", "currency", "status",
				"createDate", "detail", "Action");
		table.setWidth("100%");
		mainLayout.addComponent(table);
		mainLayout.setExpandRatio(table, 1.0f);

		setSizeFull();
		setCompositionRoot(mainLayout);
	}

	private void initEvent() {
		addContract.addClickListener(e -> {
			addContractInvoiceWindow = new AddContractInvoiceWindow(context, this);
			addContractInvoiceWindow.initNewEvent(null);
			addContractInvoiceWindow.setContract(null);
			addContractInvoiceWindow.setWidth("1500");
			UI.getCurrent().addWindow(addContractInvoiceWindow);
		});
	}

	//MenuBar组件的创建
	private MenuBar buildMenuBar(){
		status = new MenuBar();
		status.addStyleName("erp-menubar");
		List<Item> invoiceStatusList = itemService.findByGroup(ItemConstants.GROUP_INVOICE_STATUS);
		for(Item item : invoiceStatusList){
			status.addItem(item.getName(), new SearchCommand(item)).setCheckable(true);
		}
		return status;
	}
	//根据状态搜索invoice列表
	class SearchCommand implements Command{
		
		private Item item;
		
		public SearchCommand(Item item){
			this.item = item;
		}
		
		@Override
		public void menuSelected(MenuItem selectedItem) {
			for(MenuItem it : status.getItems()){
				it.setChecked(false);
			}
			selectedItem.setChecked(true);
			container.removeAllItems();
			container.addAll(contractInvoiceService.findByStatusId(item));	
		}
		
	}
	
	
	@Override
	public void refresh() {
		initData();
	}

	@Override
	public String getPathName() {
		return "Invoice Book";
	}

	@Override
	public FontAwesome getPathIcon() {
		return FontAwesome.FILE_WORD_O;
	}

	@Override
	public String getViewName() {
		return INVOICE_VIEW;
	}

	@Override
	public String getParentViewName() {
		return PhysicalView.PHYSICAL_VIEW;
	}
}
