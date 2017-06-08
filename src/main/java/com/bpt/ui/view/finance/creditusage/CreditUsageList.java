package com.bpt.ui.view.finance.creditusage;

import java.util.List;

import javax.annotation.PostConstruct;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;
import org.tepi.filtertable.paged.PagedFilterTable;

import com.bpt.service.CreditUsageService;
import com.constant.StringConstants;
import com.vaadin.data.util.BeanItemContainer;
import com.vaadin.data.util.IndexedContainer;
import com.vaadin.ui.CustomComponent;
import com.vaadin.ui.CustomTable.RowHeaderMode;
import com.vaadin.ui.VerticalLayout;

@SuppressWarnings("serial")
@Component
@Scope("prototype")
public class CreditUsageList extends CustomComponent {

	@Autowired
	private CreditUsageService creditUsageService;

	private BeanItemContainer<CreditUsageResponse> container;

	public void updateData() {
		List<CreditUsageResponse> creditUsageResponses = creditUsageService.findCreditUsageBySql();

		container.removeAllItems();
		container.addAll(creditUsageResponses);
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
		setSizeFull();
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
		
		container = new BeanItemContainer<>(CreditUsageResponse.class);
		table.setContainerDataSource(container);

		// 控制标题
		table.setColumnHeader("accountNo", StringConstants.Account_No);
		table.setColumnHeader("bank", StringConstants.Bank);
		table.setColumnHeader("creditType", StringConstants.Bank_Credit_Type);
		table.setColumnHeader("totalAmount", StringConstants.Total_Amount);
		table.setColumnHeader("utilizedAmount", StringConstants.Utilized_Amount);
		table.setColumnHeader("remainingAmout", StringConstants.Remaining_Amount);
		table.setColumnHeader("currencyName", StringConstants.Currency);

		// 控制排序和字段
		table.setVisibleColumns("accountNo", "bank", "creditType", "totalAmount", "utilizedAmount", "remainingAmout", "currencyName");

		return table;
	}

}
