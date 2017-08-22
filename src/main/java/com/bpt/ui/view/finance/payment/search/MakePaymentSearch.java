package com.bpt.ui.view.finance.payment.search;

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
import com.bpt.service.ContractPaymentService;
import com.bpt.service.MakePaymentSearchService;
import com.bpt.ui.component.ErpPagedFilterTable;
import com.bpt.ui.view.finance.payment.PayMentView;
import com.bpt.ui.view.finance.payment.UpdatePayMentWindow;
import com.bpt.ui.view.physical.Contract.Payment.PaymentDecorator;
import com.constant.StringConstants;
import com.vaadin.data.util.BeanItemContainer;
import com.vaadin.data.util.IndexedContainer;
import com.vaadin.ui.Button;
import com.vaadin.ui.CustomComponent;
import com.vaadin.ui.CustomTable;
import com.vaadin.ui.Label;
import com.vaadin.ui.UI;
import com.vaadin.ui.VerticalLayout;
import com.vaadin.ui.CustomTable.ColumnGenerator;
import com.vaadin.ui.CustomTable.RowHeaderMode;
import com.vaadin.ui.HorizontalLayout;

@SuppressWarnings("serial")
@Component
@Scope("prototype")
public class MakePaymentSearch extends CustomComponent {

	@Autowired
	private MakePaymentSearchService makePaymentSearchService;

	private BeanItemContainer<MakePaymentResponse> container;

	private MakePaymentRequest makePaymentRequest = new MakePaymentRequest();

	private PayMentView paymentView;
	
	private ErpPagedFilterTable<IndexedContainer> table;
	
	@Autowired
	private ContractPaymentService contractPaymentService;
	
	@Autowired
	private ApplicationContext context;

	public MakePaymentSearch(PayMentView paymentView) {
		this.paymentView = paymentView;
	}

	public MakePaymentRequest getMakePaymentRequest() {
		return makePaymentRequest;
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
		ErpPagedFilterTable<IndexedContainer> table = buildPagedFilterTable();
		mainLayout.addComponent(table);
		mainLayout.addComponent(table.createControls(new PagedFilterControlConfig()));
		mainLayout.setExpandRatio(table, 1.0f);

	}


	private ErpPagedFilterTable<IndexedContainer> buildPagedFilterTable() {
		table = new ErpPagedFilterTable<IndexedContainer>();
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

		container = new BeanItemContainer<>(MakePaymentResponse.class);
		table.setContainerDataSource(container);

		// 控制标题
		table.setColumnHeader("paymentRef", StringConstants.Payment_Ref);
		table.setColumnHeader("invoiceRef", StringConstants.Invoice_Ref);
		table.setColumnHeader("counterParty", StringConstants.COUNTER_PARTY);
		table.setColumnHeader("paymentTerm", StringConstants.Payment_Terms);
		table.setColumnHeader("amount", StringConstants.AMOUNT);
		table.setColumnHeader("currency", StringConstants.Currency);
		table.setColumnHeader("paymentStatus", StringConstants.STATUS);
		table.setColumnHeader("paymentRole", StringConstants.Payment_Role);
		table.setColumnHeader("paymentDueDate", StringConstants.PAYMENT_DUE_DATE);
		table.setColumnHeader("paymentDate", StringConstants.Receive_Date);
		table.setColumnHeader("createDate", StringConstants.Creat_Date);
		table.setColumnHeader("createBy", StringConstants.Requestor);
		table.setColumnHeader("detail", StringConstants.Detail);
		table.setColumnHeader("action", StringConstants.ACTION);

		SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
		table.addGeneratedColumn("paymentDueDate", new ColumnGenerator() {
			@Override
			public Object generateCell(CustomTable source, Object itemId, Object columnId) {
				MakePaymentResponse makePaymentResponse = (MakePaymentResponse) itemId;
				if (makePaymentResponse.getPaymentDueDate() != null) {
					return new Label(sdf.format(makePaymentResponse.getPaymentDueDate()));
				} else {
					return new Label("");
				}
			}
		});
		
		table.addGeneratedColumn("paymentDate", new ColumnGenerator() {
			@Override
			public Object generateCell(CustomTable source, Object itemId, Object columnId) {
				MakePaymentResponse makePaymentResponse = (MakePaymentResponse) itemId;
				if (makePaymentResponse.getPaymentDate() != null) {
					return new Label(sdf.format(makePaymentResponse.getPaymentDate()));
				} else {
					return new Label("");
				}
			}
		});
		
		table.addGeneratedColumn("createDate", new ColumnGenerator() {
			@Override
			public Object generateCell(CustomTable source, Object itemId, Object columnId) {
				MakePaymentResponse makePaymentResponse = (MakePaymentResponse) itemId;
				if (makePaymentResponse.getCreateDate() != null) {
					return new Label(sdf.format(makePaymentResponse.getCreateDate()));
				} else {
					return new Label("");
				}
			}
		});
		
		table.addGeneratedColumn("action", new ColumnGenerator() {
			@Override
			public Object generateCell(CustomTable source, Object itemId, Object columnId) {
				MakePaymentResponse elementData = (MakePaymentResponse) itemId;
				HorizontalLayout horLayout = new HorizontalLayout();
				Button editBtn = new Button("Update");
				editBtn.addStyleName("link");
				horLayout.addComponent(editBtn);
				editBtn.addClickListener(e -> {
					UpdatePayMentWindow window = context.getBean(UpdatePayMentWindow.class);
					ContractPayment contractPayment = contractPaymentService.findByPaymentRef(elementData.getPaymentRef());
					window.initData(contractPayment);
					window.setWidth("1200px");
					UI.getCurrent().addWindow(window);

				});
				return horLayout;
			}
		});
		
		
		
		table.setVisibleColumns("paymentRef", "invoiceRef", "counterParty", "paymentTerm", "amount", "currency",
				"paymentStatus", "paymentRole", "paymentDueDate", "paymentDate", "createDate", "createBy", "detail",
				"action");

		return table;
	}

	// 更新数据
	public void updateData() {
		List<MakePaymentResponse> makePaymentResponses = makePaymentSearchService
				.findMakePaymentBySql(makePaymentRequest);

		container.removeAllItems();
		container.addAll(makePaymentResponses);
	}

}
