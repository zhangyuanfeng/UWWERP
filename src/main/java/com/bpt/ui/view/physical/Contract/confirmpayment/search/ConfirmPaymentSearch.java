package com.bpt.ui.view.physical.Contract.confirmpayment.search;

import java.text.SimpleDateFormat;
import java.util.List;

import javax.annotation.PostConstruct;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;
import org.tepi.filtertable.paged.PagedFilterControlConfig;
import org.tepi.filtertable.paged.PagedFilterTable;

import com.bpt.entity.ContractPayment;
import com.bpt.service.ConfirmPaymentSearchService;
import com.bpt.service.ContractPaymentService;
import com.bpt.ui.view.physical.Contract.Payment.PaymentDecorator;
import com.bpt.ui.view.physical.Contract.confirmpayment.ConfirmPaymentView;
import com.bpt.ui.view.physical.Contract.confirmpayment.ConfirmPaymentWindow;
import com.constant.StringConstants;
import com.vaadin.data.util.BeanItemContainer;
import com.vaadin.data.util.IndexedContainer;
import com.vaadin.ui.Button;
import com.vaadin.ui.CustomComponent;
import com.vaadin.ui.CustomTable;
import com.vaadin.ui.CustomTable.ColumnGenerator;
import com.vaadin.ui.CustomTable.RowHeaderMode;
import com.vaadin.ui.HorizontalLayout;
import com.vaadin.ui.Label;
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

	private PagedFilterTable<IndexedContainer> table;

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

		table.setPageLength(StringConstants.PAGE_LENGTH);
		table.setContainerDataSource(container);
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
		table = buildPagedFilterTable();
		mainLayout.addComponent(table);
		mainLayout.addComponent(table.createControls(new PagedFilterControlConfig()));
		mainLayout.setExpandRatio(table, 1.0f);

	}

	private PagedFilterTable<IndexedContainer> buildPagedFilterTable() {
		table = new PagedFilterTable<IndexedContainer>();

		table.setWidth("100%");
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
		
		
		SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
		table.addGeneratedColumn("paymentDate", new ColumnGenerator() {
			@Override
			public Object generateCell(CustomTable source, Object itemId, Object columnId) {
				ConfirmPaymentResponse confirmPaymentResponse = (ConfirmPaymentResponse) itemId;
				if (confirmPaymentResponse.getPaymentDate() != null) {
					return new Label(sdf.format(confirmPaymentResponse.getPaymentDate()));
				} else {
					return new Label();
				}
			}
		});

		table.addGeneratedColumn("action", new ColumnGenerator() {
			@Override
			public Object generateCell(CustomTable source, Object itemId, Object columnId) {
				HorizontalLayout horLayout = new HorizontalLayout();

				ConfirmPaymentResponse confirmPaymentResponse = (ConfirmPaymentResponse) itemId;
				Button confirmBtn = new Button(StringConstants.Confirm);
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
		table.setPageLength(StringConstants.PAGE_LENGTH);
		table.setContainerDataSource(container);
		

		// 控制标题
		table.setColumnHeader("paymentRef", StringConstants.Payment_Ref);
		table.setColumnHeader("counterParty", StringConstants.COUNTER_PARTY);
		table.setColumnHeader("paymentTerm", StringConstants.Payment_Terms);
		table.setColumnHeader("invoiceType", StringConstants.Invoice_Type);
		table.setColumnHeader("amount", StringConstants.AMOUNT);
		table.setColumnHeader("currency", StringConstants.Currency);
		table.setColumnHeader("paymentRole", StringConstants.Payment_Role);
		table.setColumnHeader("bank", StringConstants.Bank);
		table.setColumnHeader("accountNo", StringConstants.USER_ACCOUNT);
		table.setColumnHeader("resourceRef", StringConstants.RESOURCE_REF);
		table.setColumnHeader("paymentDate", StringConstants.Payment_Date);
		table.setColumnHeader("creatDate", StringConstants.Creat_Date);
		table.setColumnHeader("creatBy", StringConstants.Creat_By);
		table.setColumnHeader("action", StringConstants.ACTION);

		// 控制排序和字段
		table.setVisibleColumns("paymentRef", "counterParty", "paymentTerm", "invoiceType","amount", "currency", "paymentRole",
				"bank", "accountNo", "resourceRef", "paymentDate", "creatDate", "creatBy", "action");

		return table;
	}

}
