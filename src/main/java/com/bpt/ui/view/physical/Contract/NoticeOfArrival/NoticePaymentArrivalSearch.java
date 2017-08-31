package com.bpt.ui.view.physical.Contract.NoticeOfArrival;

import java.text.SimpleDateFormat;
import javax.annotation.PostConstruct;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;
import org.tepi.filtertable.paged.PagedFilterControlConfig;
import com.bpt.service.ArrivalNoticeService;
import com.bpt.ui.component.ErpPagedFilterTable;
import com.bpt.ui.view.finance.noticeofarrival.NoticeArrivalResponse;
import com.bpt.ui.view.physical.Contract.Payment.PaymentDecorator;
import com.constant.StringConstants;
import com.vaadin.data.util.BeanItemContainer;
import com.vaadin.data.util.IndexedContainer;
import com.vaadin.ui.CustomComponent;
import com.vaadin.ui.CustomTable;
import com.vaadin.ui.Label;
import com.vaadin.ui.VerticalLayout;
import com.vaadin.ui.CustomTable.ColumnGenerator;
import com.vaadin.ui.CustomTable.RowHeaderMode;

@SuppressWarnings("serial")
@Component
@Scope("prototype")
public class NoticePaymentArrivalSearch extends CustomComponent {

	@Autowired
	private ArrivalNoticeService arrivalNoticeService;

	private BeanItemContainer<NoticeArrivalResponse> container;

	private ErpPagedFilterTable<IndexedContainer> table;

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
		table.setColumnHeader("resourceRef", StringConstants.CONTRACT_RESOURCE_REF);
		table.setColumnHeader("lcReference", StringConstants.LC_Reference);
		table.setColumnHeader("loadValue", StringConstants.LOAD_PORT_SPEC_FE);
		table.setColumnHeader("paymentDueDate", StringConstants.PAYMENT_DUE_DATE);
		table.setColumnHeader("paymentStatusName", StringConstants.PAYMENT_STATUS);
		table.setColumnHeader("contractOperatorUserName", StringConstants.CONTRACT_OPERATOR);
		table.setColumnHeader("noticeUserName", StringConstants.ACK_ED_BY);
		table.setColumnHeader("noticeDate", StringConstants.ACK_ED_DATE);
		table.setColumnHeader("noticeOperatorUserName", StringConstants.UPLOAD_ED_BY);
		table.setColumnHeader("createDate", StringConstants.CREATE_DATE);

		SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
		table.addGeneratedColumn("paymentDueDate", new ColumnGenerator() {
			@Override
			public Object generateCell(CustomTable source, Object itemId, Object columnId) {
				NoticeArrivalResponse item = (NoticeArrivalResponse) itemId;
				if (item.getPaymentDueDate() == null)
					return null;
				return new Label(sdf.format(item.getPaymentDueDate()));

			}
		});

		table.addGeneratedColumn("createDate", new ColumnGenerator() {
			@Override
			public Object generateCell(CustomTable source, Object itemId, Object columnId) {
				NoticeArrivalResponse item = (NoticeArrivalResponse) itemId;
				if (item.getCreateDate() == null)
					return null;
				return new Label(sdf.format(item.getCreateDate()));

			}
		});

		table.addGeneratedColumn("noticeDate", new ColumnGenerator() {
			@Override
			public Object generateCell(CustomTable source, Object itemId, Object columnId) {
				NoticeArrivalResponse item = (NoticeArrivalResponse) itemId;
				if (item.getNoticeDate() == null)
					return null;
				return new Label(sdf.format(item.getNoticeDate()));

			}
		});

		table.setVisibleColumns("resourceRef", "lcReference", "loadValue", "paymentDueDate", "paymentStatusName",
				"contractOperatorUserName", "noticeUserName", "noticeDate", "noticeOperatorUserName", "createDate");

		return table;
	}

	// 更新数据
	public void updateData() {
		container.removeAllItems();
		container.addAll(arrivalNoticeService.findAllResponse());
	}

}
