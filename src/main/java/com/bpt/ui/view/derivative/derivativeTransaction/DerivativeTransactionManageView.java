package com.bpt.ui.view.derivative.derivativeTransaction;

import javax.annotation.PostConstruct;

import org.springframework.beans.factory.annotation.Autowired;

import com.bpt.entity.DerivativeTransaction;
import com.bpt.service.DerivativeTransactionService;
import com.bpt.ui.view.BaseView;
import com.bpt.ui.view.derivative.DerivativeView;
import com.bpt.ui.view.excel.ExcelView;
import com.bpt.util.NumberUtils;
import com.vaadin.v7.data.util.BeanItemContainer;
import com.vaadin.navigator.ViewChangeListener.ViewChangeEvent;
import com.vaadin.server.FontAwesome;
import com.vaadin.spring.annotation.SpringView;
import com.vaadin.spring.annotation.UIScope;
import com.vaadin.ui.CustomComponent;
import com.vaadin.v7.ui.Label;
import com.vaadin.v7.ui.Table;
import com.vaadin.v7.ui.Table.ColumnGenerator;
import com.vaadin.v7.ui.VerticalLayout;

@SuppressWarnings("serial")
@UIScope
@SpringView(name = DerivativeTransactionManageView.DERIVATIVE_TRANSACTION_MANAGE_VIEW)
public class DerivativeTransactionManageView extends CustomComponent implements BaseView {

	public final static String DERIVATIVE_TRANSACTION_MANAGE_VIEW = "derivativeTransactionManageView";
	
	private BeanItemContainer<DerivativeTransaction> container;
	
	@Autowired
	private DerivativeTransactionService derivativeTransactionService;
	
	@PostConstruct
	private void init() {
		initUI();
	}
	
	private void initUI() {
		// 主布局
		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.addStyleName("erp-box-block");
		mainLayout.setSizeFull();
		mainLayout.setSpacing(true);
		setCompositionRoot(mainLayout);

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
		contentLayout.setExpandRatio(table, 1f);

		setSizeFull();
		setCompositionRoot(mainLayout);
	}
	
	private Table buildTable() {

		Table table = new Table();

		container = new BeanItemContainer<DerivativeTransaction>(DerivativeTransaction.class);
		container.removeAllItems();
		
		table.setContainerDataSource(container);
		// 表格样式
		table.addStyleName("erp-table erp-table-striped");

		table.setSelectable(true);

		table.setColumnHeader("id", "ID");
		table.setColumnHeader("account", "Account");
		table.setColumnHeader("productCode", "Product Code");
		table.setColumnHeader("tradeType", "Trading Type");
		table.setColumnHeader("positionType", "Position Type");
		table.setColumnHeader("lot", "Trading Lot");
		table.setColumnHeader("price", "Trading Price");
		table.setColumnHeader("tradeDate", "Trading Time");

		table.addGeneratedColumn("id", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				DerivativeTransaction elementData = (DerivativeTransaction) itemId;
				if (elementData.getId() != null) {
					return new Label(elementData.getId().toString());
				} else
					return new Label();
			}
		});
		
		table.addGeneratedColumn("account", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				DerivativeTransaction elementData = (DerivativeTransaction) itemId;
				if (elementData.getDerivativeAccount() != null) {
					return new Label(elementData.getDerivativeAccount().getAccountName());
				} else
					return new Label();
			}
		});

		table.addGeneratedColumn("productCode", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				DerivativeTransaction elementData = (DerivativeTransaction) itemId;
				if (elementData.getProduct() != null) {
					return new Label(elementData.getProduct().getProductCode());
				} else
					return new Label();
			}
		});

		table.addGeneratedColumn("tradeType", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				DerivativeTransaction elementData = (DerivativeTransaction) itemId;
				if (elementData.getTradeType() != null) {
					return new Label(elementData.getTradeType().getName());
				} else
					return new Label();
			}
		});
		
		table.addGeneratedColumn("positionType", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				DerivativeTransaction elementData = (DerivativeTransaction) itemId;
				if (elementData.getPositionType() != null) {
					return new Label(elementData.getPositionType().getName());
				} else
					return new Label();
			}
		});

		table.addGeneratedColumn("price", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				DerivativeTransaction elementData = (DerivativeTransaction) itemId;
				return new Label(NumberUtils.toString(elementData.getPrice()));
			}
		});
		
		table.setVisibleColumns("id", "account", "productCode", "tradeType", "positionType", "lot", "price", "tradeDate");

		container.addAll(derivativeTransactionService.findAll());

		return table;
	}
	
	@Override
	public void enter(ViewChangeEvent event) {
		init();
	}

	@Override
	public String getPathName() {
		return "Derivative Transaction list";
	}

	@Override
	public FontAwesome getPathIcon() {
		return FontAwesome.FILE_EXCEL_O;
	}

	@Override
	public String getViewName() {
		return DERIVATIVE_TRANSACTION_MANAGE_VIEW;
	}

	@Override
	public String getParentViewName() {
		return DerivativeView.DERIVATIVE_VIEW;
	}
}
