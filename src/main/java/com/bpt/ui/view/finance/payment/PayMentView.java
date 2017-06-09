package com.bpt.ui.view.finance.payment;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;

import com.bpt.entity.ContractPayment;
import com.bpt.entity.Item;
import com.bpt.service.ContractPaymentService;
import com.bpt.service.ItemService;
import com.bpt.ui.view.BaseView;
import com.bpt.ui.view.finance.FinanceView;
import com.constant.ItemConstants;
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
import com.vaadin.ui.Table;
import com.vaadin.ui.Table.ColumnGenerator;
import com.vaadin.ui.UI;
import com.vaadin.ui.VerticalLayout;

@SuppressWarnings("serial")
@UIScope
@SpringView(name = PayMentView.PAYMENT_VIEW)
public class PayMentView extends CustomComponent implements BaseView {

	public final static String PAYMENT_VIEW = "payMentView";
	private BeanItemContainer<ContractPayment> container;
	private Table table;

	@Autowired
	private ItemService itemService;
	@Autowired
	private ContractPaymentService contractPaymentService;
	private ApplicationContext context;

	private List<ContractPayment> paymentList = new ArrayList<>();

	public PayMentView(@Autowired ApplicationContext context) {
		this.context = context;
		itemService = context.getBean(ItemService.class);
		contractPaymentService = context.getBean(ContractPaymentService.class);
		initUI();
		initData();
	}

	public void initUI() {
		// 主布局
		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.addStyleName("erp-box-block");
		mainLayout.setSizeFull();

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
		contentLayout.setExpandRatio(table, 1.0f);

		setCompositionRoot(mainLayout);
		setSizeFull();
	}

	public void initData() {
		paymentList.clear();

		Item status = itemService.findById(ItemConstants.ITEM_APPROVED);

		// 只显示 Payment Role 为 AP 的 Payment
		List<ContractPayment> contractPaymentList = contractPaymentService.findByPaymentStatus(status);
		for (ContractPayment contractPayment : contractPaymentList) {
			if (contractPayment.getPayRole().getId() == ItemConstants.ITEM_COST_AP) {
				paymentList.add(contractPayment);
			}
		}
		container.removeAllItems();
		container.addAll(paymentList);
	}

	public Table buildTable() {
		table = new Table();
		table.addStyleName("erp-table erp-table-striped");
		container = new BeanItemContainer<ContractPayment>(ContractPayment.class);
		table.setContainerDataSource(container);

		table.setColumnHeader("paymentRef", StringConstants.Payment_Ref);
		table.setColumnHeader("counterParty", StringConstants.COUNTER_PARTY);
		table.setColumnHeader("paymentTerm", StringConstants.Payment_Terms);
		table.setColumnHeader("amount", StringConstants.AMOUNT);
		table.setColumnHeader("currency", StringConstants.Currency);
		table.setColumnHeader("status", StringConstants.STATUS);
		table.setColumnHeader("payRole", StringConstants.Payment_Role);
		table.setColumnHeader("paymentDueDate", StringConstants.Payment_Due_Date);
		table.setColumnHeader("paymentDate", StringConstants.Payment_Date);
		table.setColumnHeader("createTime", StringConstants.Creat_Date);
        table.setColumnHeader("requester", StringConstants.Requestor);
		table.setColumnHeader("detail", StringConstants.Detail);
		table.setColumnHeader("action", StringConstants.ACTION);

		table.addGeneratedColumn("paymentRef", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				ContractPayment elementData = (ContractPayment) itemId;
				return new Label(elementData.getPaymentRef());
			}
		});

		table.addGeneratedColumn("counterParty", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				ContractPayment elementData = (ContractPayment) itemId;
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
				return new Label(elementData.getPayRole() == null ? "" : elementData.getPayRole().getName());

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
		
		SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        table.addGeneratedColumn("createTime", new ColumnGenerator() {
            @Override
            public Object generateCell(final Table source, final Object itemId, Object columnId) {
                ContractPayment elementData = (ContractPayment) itemId;
                if (elementData.getCreateTime() == null)
                    return new Label();
                return new Label(sdf.format(elementData.getCreateTime()));

            }
        });

		table.addGeneratedColumn("requester", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				ContractPayment elementData = (ContractPayment) itemId;
				if (elementData.getRequester() == null)
					return new Label("");
				return new Label(elementData.getRequester().getFirstname() + elementData.getRequester().getLastname());

			}
		});

		table.addGeneratedColumn("action", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				ContractPayment elementData = (ContractPayment) itemId;
				HorizontalLayout horLayout = new HorizontalLayout();
				Button editBtn = new Button("Update");
				editBtn.addStyleName("link");
				horLayout.addComponent(editBtn);
				editBtn.addClickListener(e -> {
					UpdatePayMentWindow window = context.getBean(UpdatePayMentWindow.class);
					window.initData(elementData);
					window.setWidth("1200px");
					UI.getCurrent().addWindow(window);

				});
				return horLayout;

			}
		});

		table.setVisibleColumns("paymentRef", "counterParty", "paymentTerm", "amount", "currency", "status", "payRole",
				"paymentDueDate", "paymentDate", "createTime", "requester", "detail", "action");

		return table;
	}

	@Override
	public void enter(ViewChangeEvent event) {
		initData();
	}

	@Override
	public String getPathName() {
		return StringConstants.Make_Payment;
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
		return FinanceView.FINANCE_VIEW;
	}

	public void refresh() {
		initData();
	}

}
