package com.bpt.ui.view.physical.Contract.Payment;

import java.util.List;

import javax.annotation.PostConstruct;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;

import com.bpt.entity.ContractPayment;
import com.bpt.entity.Item;
import com.bpt.service.ContractPaymentService;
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
import com.vaadin.ui.UI;
import com.vaadin.ui.VerticalLayout;
import com.vaadin.ui.Table.ColumnGenerator;

@SuppressWarnings("serial")
@UIScope
@SpringView(name = PaymentView.PAYMENT_VIEW)
public class PaymentView extends CustomComponent implements BaseView, PaymentRefresh {

	public final static String PAYMENT_VIEW = "PaymentView";
	@Autowired
	private ContractPaymentService contractPaymentService;
	@Autowired
	private ApplicationContext context;
	@Autowired
	private ItemService itemService;
	private Table table;
	private BeanItemContainer<ContractPayment> container;
	private AddContractPaymentWindow addContractPaymentWindow;
	private Button addContract;
	private MenuBar status;

	@PostConstruct
	private void init() {
		initUI();
		initData();
		initEvent();
	}

	private void initEvent() {
		addContract.addClickListener(e -> {
			addContractPaymentWindow = new AddContractPaymentWindow(context, this);
			addContractPaymentWindow.initNewEvent(null);
			addContractPaymentWindow.setContract(null);
			addContractPaymentWindow.setWidth("1350px"); 
			UI.getCurrent().addWindow(addContractPaymentWindow);
		});
	}

	private void initData() {
		container.removeAllItems();
		container.addAll(contractPaymentService.findAll());
	}

	private void initUI() {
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
		MenuBar menuBar = buildMenuBar();
		barlayout.addComponent(menuBar);

		// 按钮
		addContract = new Button("New Payment");
		addContract.setIcon(FontAwesome.PLUS);
		addContract.addStyleName("erp-btn erp-primary erp-pull-right");
		barlayout.addComponent(addContract);

		table = new Table();
		table.setSizeFull();
		table.addStyleName("erp-table erp-table-striped");
		container = new BeanItemContainer<ContractPayment>(ContractPayment.class);
		table.setContainerDataSource(container);
		table.setColumnHeader("paymentRef", "Payment Ref");
		table.setColumnHeader("counterParty", "Counterparty");
		table.setColumnHeader("paymentTerm", "Payment Term");
		table.setColumnHeader("amount", "Amount");
		table.setColumnHeader("currency", "Currency");
		table.setColumnHeader("status", "Status");
		table.setColumnHeader("payRole", "PayMent Role");
		table.setColumnHeader("estPaymentDate", "Est. Payment Date");
		table.setColumnHeader("paymentDate", "Payment Date");
		table.setColumnHeader("requestPaymentDate", "Request Date");
		table.setColumnHeader("requestBy", "Request By");
		table.setColumnHeader("detail", "Detail");
		table.setColumnHeader("Action", "Action");
		table.addGeneratedColumn("counterParty", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				ContractPayment elementData = (ContractPayment) itemId;
				if (elementData.getCounterparty() == null)
					return null;
				return new Label(elementData.getCounterparty().getCompanyName());

			}
		});
		table.addGeneratedColumn("paymentTerm", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				ContractPayment elementData = (ContractPayment) itemId;
				if (elementData.getPaymentTerm() != null)
					return new Label(elementData.getPaymentTerm().getName());
				else
					return new Label();
			}
		});
		table.addGeneratedColumn("status", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				ContractPayment elementData = (ContractPayment) itemId;
				return new Label(elementData.getPaymentStatus().getName());

			}
		});
		
		table.addGeneratedColumn("payRole", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				ContractPayment elementData = (ContractPayment) itemId;
				return new Label(elementData.getPayRole()==null? "":elementData.getPayRole().getName());
			}
		});

		
		table.addGeneratedColumn("currency", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				ContractPayment elementData = (ContractPayment) itemId;
				if (elementData.getCurrency() == null)
					return new Label("");
				return new Label(elementData.getCurrency().getName());

			}
		});
		table.addGeneratedColumn("requestBy", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				ContractPayment elementData = (ContractPayment) itemId;
				if (elementData.getRequester() == null)
					return new Label("");
				return new Label(elementData.getRequester().getFirstname() + elementData.getRequester().getLastname());

			}
		});
		table.addGeneratedColumn("Action", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				ContractPayment elementData = (ContractPayment) itemId;
				HorizontalLayout operationLayout = new HorizontalLayout();

				if (elementData.getPaymentStatus().getId() == ItemConstants.ITEM_PAYMENT_DRAFT
						|| elementData.getPaymentStatus().getId() == ItemConstants.ITEM_PAYMENT_REJECT) {
					Button editButton = new Button("Edit");
					editButton.addClickListener(e -> {
						addContractPaymentWindow = new AddContractPaymentWindow(context, PaymentView.this);
						addContractPaymentWindow.initEditData(elementData);
						addContractPaymentWindow.setContract(null);
						addContractPaymentWindow.setWidth("1350px");
						UI.getCurrent().addWindow(addContractPaymentWindow);
					});
					editButton.setStyleName("link");
					operationLayout.addComponents(editButton);
				}
				Button browseButton = new Button("Browse");
				browseButton.addClickListener(e -> {
					BrowsePaymentWindow browsePaymentWindow = context.getBean(BrowsePaymentWindow.class);
					browsePaymentWindow.initData(elementData);
					browsePaymentWindow.setWidth("1500");
					UI.getCurrent().addWindow(browsePaymentWindow);
				});
				browseButton.addStyleName("link erp-txt-blue");

				operationLayout.addComponents(browseButton);

				return operationLayout;
			}
		});
		table.setVisibleColumns("paymentRef", "counterParty", "paymentTerm", "amount", "currency", "status", "payRole",
				"estPaymentDate", "paymentDate", "requestPaymentDate", "requestBy", "detail", "Action");
		table.setWidth("100%");
		mainLayout.addComponent(table);
		mainLayout.setExpandRatio(table, 1.0f);

		setSizeFull();
		setCompositionRoot(mainLayout);
	}

	// MenuBar组件的创建
	private MenuBar buildMenuBar() {
		status = new MenuBar();
		status.addStyleName("erp-menubar");
		List<Item> paymentStatusList = itemService.findByGroup(ItemConstants.GROUP_PAYMENT_STATUS);
		for (Item item : paymentStatusList) {
			status.addItem(item.getName(), new SearchCommand(item)).setCheckable(true);
		}
		return status;
	}

	// 根据状态搜索payment列表
	class SearchCommand implements Command {
		private Item item;

		public SearchCommand(Item item) {
			this.item = item;
		}

		@Override
		public void menuSelected(MenuItem selectedItem) {
			for (MenuItem it : status.getItems()) {
				it.setChecked(false);
			}
			selectedItem.setChecked(true);
			container.removeAllItems();
			container.addAll(contractPaymentService.findByPaymentStatus(item));
		}

	}

	@Override
	public void enter(ViewChangeEvent event) {
		initData();
	}

	@Override
	public void refresh() {
		initData();
	}

	@Override
	public String getPathName() {
		return "Payment Book";
	}

	@Override
	public FontAwesome getPathIcon() {
		return FontAwesome.FILE_WORD_O;
	}

	@Override
	public String getViewName() {
		return PAYMENT_VIEW;
	}

	@Override
	public String getParentViewName() {
		return PhysicalView.PHYSICAL_VIEW;
	}
}
