package com.bpt.ui.view.physical.Contract.confirmpayment.search;

import java.util.List;

import javax.annotation.PostConstruct;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;
import org.tepi.filtertable.paged.PagedFilterTable;

import com.bpt.entity.ContractPayment;
import com.bpt.service.ConfirmPaymentSearchService;
import com.bpt.service.ContractPaymentService;
import com.bpt.ui.view.physical.Contract.Payment.PaymentDecorator;
import com.bpt.ui.view.physical.Contract.confirmpayment.ConfirmPaymentView;
import com.bpt.ui.view.physical.Contract.confirmpayment.ConfirmPaymentWindow;
import com.vaadin.data.util.BeanItemContainer;
import com.vaadin.data.util.IndexedContainer;
import com.vaadin.ui.Button;
import com.vaadin.ui.CustomComponent;
import com.vaadin.ui.CustomTable;
import com.vaadin.ui.CustomTable.ColumnGenerator;
import com.vaadin.ui.CustomTable.RowHeaderMode;
import com.vaadin.ui.HorizontalLayout;
import com.vaadin.ui.UI;
import com.vaadin.ui.VerticalLayout;

@SuppressWarnings("serial")
@Component
@Scope("prototype")
public class ConfirmPaymentSearch extends CustomComponent {

	@Autowired
	private ApplicationContext context;
	@Autowired
	private ConfirmPaymentSearchService confirmPaymentSearchService;
	@Autowired
	private ContractPaymentService contractPaymentService;

	private ConfirmPaymentView confirmPaymentView;
	private BeanItemContainer<ConfirmPaymentResponse> container;
	private ConfirmPaymentRequest confirmPaymentRequest = new ConfirmPaymentRequest();

	public ConfirmPaymentSearch(ConfirmPaymentView confirmPaymentView) {
		this.confirmPaymentView = confirmPaymentView;
	}

	public ConfirmPaymentRequest getConfirmPaymentRequest() {
		return confirmPaymentRequest;
	}

	public void updateData() {
		List<ConfirmPaymentResponse> confirmPaymentResponses = confirmPaymentSearchService
				.findContractPaymentBySql(confirmPaymentRequest);

		container.removeAllItems();
		container.addAll(confirmPaymentResponses);
	}

	@PostConstruct
	private void init() {
		initUI();
	}

	private void initUI() {
		setSizeFull();

		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.setSpacing(true);
		mainLayout.addStyleName("erp-box-block");
		mainLayout.setSizeFull();
		setCompositionRoot(mainLayout);

		// 表格
		PagedFilterTable<IndexedContainer> table = buildPagedFilterTable();
		mainLayout.addComponent(table);
		mainLayout.setExpandRatio(table, 1.0f);

	}

	private PagedFilterTable<IndexedContainer> buildPagedFilterTable() {
		PagedFilterTable<IndexedContainer> table = new PagedFilterTable<IndexedContainer>();
		table.setSizeFull();
		table.setFilterBarVisible(true);
		table.addStyleName("erp-table erp-table-striped");

		table.setSelectable(true);
		table.setImmediate(true);
		table.setMultiSelect(true);

		table.setRowHeaderMode(RowHeaderMode.INDEX);
		table.setColumnReorderingAllowed(true);
		table.setColumnCollapsingAllowed(true);
		table.setFilterDecorator(new PaymentDecorator());

		table.addGeneratedColumn("action", new ColumnGenerator() {
			@Override
			public Object generateCell(CustomTable source, Object itemId, Object columnId) {
				HorizontalLayout horLayout = new HorizontalLayout();

				ConfirmPaymentResponse confirmPaymentResponse = (ConfirmPaymentResponse) itemId;
				Button confirmBtn = new Button("Confirm");
				confirmBtn.addStyleName("erp-txt-blue link");
				horLayout.addComponent(confirmBtn);
				confirmBtn.addClickListener(e -> {
					ContractPayment contractPayment = contractPaymentService
							.findById(confirmPaymentResponse.getPaymentId());
					ConfirmPaymentWindow window = context.getBean(ConfirmPaymentWindow.class);
					window.initData(contractPayment);
					UI.getCurrent().addWindow(window);
				});

				return horLayout;
			}
		});

		container = new BeanItemContainer<>(ConfirmPaymentResponse.class);
		table.setContainerDataSource(container);

		// 控制标题
		table.setColumnHeader("paymentRef", "Payment Ref");
		table.setColumnHeader("counterParty", "Counterparty");
		table.setColumnHeader("paymentTerm", "Payment Term");
		table.setColumnHeader("amount", "Amount");
		table.setColumnHeader("currency", "Currency");
		table.setColumnHeader("paymentRole", "payment Role");
		table.setColumnHeader("bank", "Bank");
		table.setColumnHeader("accountNo", "Account");
		table.setColumnHeader("contractRef", "Contract Ref");
		table.setColumnHeader("paymentDate", "Payment Date");
		table.setColumnHeader("creatDate", "Creat Date");
		table.setColumnHeader("creatBy", "Creat By");
		table.setColumnHeader("action", "Action");

		// 控制排序和字段
		table.setVisibleColumns("paymentRef", "counterParty", "paymentTerm", "amount", "currency", "paymentRole",
				"bank", "accountNo", "contractRef", "paymentDate", "creatDate", "creatBy", "action");

		return table;
	}

}
