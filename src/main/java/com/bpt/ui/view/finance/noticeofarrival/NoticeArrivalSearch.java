package com.bpt.ui.view.finance.noticeofarrival;

import java.text.SimpleDateFormat;
import java.util.List;

import javax.annotation.PostConstruct;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;
import org.tepi.filtertable.paged.PagedFilterControlConfig;
import org.tepi.filtertable.paged.PagedFilterTable;

import com.bpt.entity.ArrivalNotice;
import com.bpt.entity.ContractPayment;
import com.bpt.service.ArrivalNoticeService;
import com.bpt.service.ContractPaymentService;
import com.bpt.service.MakePaymentSearchService;
import com.bpt.ui.component.ErpPagedFilterTable;
import com.bpt.ui.view.finance.FinanceView;
import com.bpt.ui.view.finance.payment.PayMentView;
import com.bpt.ui.view.finance.payment.UpdatePayMentWindow;
import com.bpt.ui.view.physical.Contract.Cost.AddCostWindow;
import com.bpt.ui.view.physical.Contract.Payment.PaymentDecorator;
import com.constant.StringConstants;
import com.vaadin.data.util.BeanItemContainer;
import com.vaadin.data.util.IndexedContainer;
import com.vaadin.server.FontAwesome;
import com.vaadin.ui.Button;
import com.vaadin.ui.CssLayout;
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
public class NoticeArrivalSearch extends CustomComponent {

	@Autowired
	private ArrivalNoticeService arrivalNoticeService;

	private BeanItemContainer<NoticeArrivalResponse> container;
	
	private Button addNoa;
	
	private ErpPagedFilterTable<IndexedContainer> table;
	
	@Autowired
	private ApplicationContext context;

	@PostConstruct
	private void init() {
		initUI();
		
		addNoa.addClickListener(e -> {
			UI.getCurrent().getNavigator().navigateTo(QueryContractByLCView.QUERYCONTRACTBYLC_VIEW);
		});
	}
	
	private void initUI() {
		setSizeFull();

		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.setSpacing(true);
		mainLayout.addStyleName("erp-box-block");
		mainLayout.setSizeFull();
		setCompositionRoot(mainLayout);

		CssLayout menuBar = new CssLayout();
		mainLayout.setWidth("100%");
		mainLayout.addComponent(menuBar);
			
		addNoa = new Button(StringConstants.Add_New_Arrival);
		addNoa.setIcon(FontAwesome.PLUS);
		addNoa.addStyleName("erp-btn erp-primary erp-pull-right");
		menuBar.addComponent(addNoa);
		
		// 表格
		table = buildPagedFilterTable();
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

		container = new BeanItemContainer<>(NoticeArrivalResponse.class);
		table.setContainerDataSource(container);

		// 控制标题
		table.setColumnHeader("contractRef", StringConstants.CONTRACT_REFERENCE);
		table.setColumnHeader("lcRef", StringConstants.LC_Reference);
		table.setColumnHeader("paymentDueDate", StringConstants.PAYMENT_DUE_DATE);
		table.setColumnHeader("notice", StringConstants.NOTICEBY);
		table.setColumnHeader("noticeDate", StringConstants.NOTICEDATE);
		table.setColumnHeader("createDate", StringConstants.Creat_Date);
		table.setColumnHeader("operatorId", StringConstants.Requestor);

		SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
		table.addGeneratedColumn("paymentDueDate", new ColumnGenerator() {
			@Override
			public Object generateCell(CustomTable source, Object itemId, Object columnId) {
				NoticeArrivalResponse item = (NoticeArrivalResponse) itemId;
				if (item.getPaymentDueDate() != null) {
					return new Label(sdf.format(item.getPaymentDueDate()));
				} else {
					return new Label("");
				}
			}
		});
		

		table.addGeneratedColumn("createDate", new ColumnGenerator() {
			@Override
			public Object generateCell(CustomTable source, Object itemId, Object columnId) {
				NoticeArrivalResponse item = (NoticeArrivalResponse) itemId;
				if (item.getCreateDate() != null) {
					return new Label(sdf.format(item.getCreateDate()));
				} else {
					return new Label("");
				}
			}
		});
		
		table.addGeneratedColumn("noticeDate", new ColumnGenerator() {
			@Override
			public Object generateCell(CustomTable source, Object itemId, Object columnId) {
				NoticeArrivalResponse item = (NoticeArrivalResponse) itemId;
				if (item.getNoticeDate() != null) {
					return new Label(sdf.format(item.getNoticeDate()));
				} else {
					return new Label("");
				}
			}
		});
		
		table.setVisibleColumns("contractRef", "lcRef", "paymentDueDate", "notice", "noticeDate", "operatorId", "createDate");

		return table;
	}

	// 更新数据
	public void updateData() {
		container.removeAllItems();
		container.addAll(arrivalNoticeService.findAllResponse());
	}

}
