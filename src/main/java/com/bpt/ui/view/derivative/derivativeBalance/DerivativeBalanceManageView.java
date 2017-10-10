package com.bpt.ui.view.derivative.derivativeBalance;

import java.text.SimpleDateFormat;

import javax.annotation.PostConstruct;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;

import com.bpt.entity.DerivativeBalance;
import com.bpt.service.DerivativeBalanceService;
import com.bpt.ui.view.BaseView;
import com.bpt.ui.view.derivative.DerivativeView;
import com.bpt.ui.view.excel.ExcelView;
import com.bpt.ui.view.physical.Contract.BrowContractDetailWindow;
import com.bpt.util.NumberUtils;
import com.vaadin.v7.data.util.BeanItemContainer;
import com.vaadin.navigator.ViewChangeListener.ViewChangeEvent;
import com.vaadin.server.FontAwesome;
import com.vaadin.spring.annotation.SpringView;
import com.vaadin.spring.annotation.UIScope;
import com.vaadin.ui.Button;
import com.vaadin.ui.CustomComponent;
import com.vaadin.v7.ui.Label;
import com.vaadin.v7.ui.Table;
import com.vaadin.ui.UI;
import com.vaadin.v7.ui.Table.ColumnGenerator;
import com.vaadin.v7.ui.VerticalLayout;

@SuppressWarnings("serial")
@UIScope
@SpringView(name = DerivativeBalanceManageView.DERIVATIVE_BALANCE_MANAGE_VIEW)
public class DerivativeBalanceManageView extends CustomComponent implements BaseView {

	public final static String DERIVATIVE_BALANCE_MANAGE_VIEW = "derivativeBalanceManageView";
	
	private BeanItemContainer<DerivativeBalance> container;
	
	@Autowired
	private DerivativeBalanceService derivativeBalanceService;
	
	@Autowired
	private ApplicationContext context;
	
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

		container = new BeanItemContainer<DerivativeBalance>(DerivativeBalance.class);
		container.removeAllItems();
		
		table.setContainerDataSource(container);
		// 表格样式
		table.addStyleName("erp-table erp-table-striped");

		table.setSelectable(true);

		table.setColumnHeader("id", "ID");
		table.setColumnHeader("tradeDate", "Trading Time");
		table.setColumnHeader("account", "Account");
		table.setColumnHeader("balanceAmount", "Balance Amount");
		table.setColumnHeader("realizedAmount", "Realized Amount");
		table.setColumnHeader("unrealizedAmount", "Unrealized Amount");
		table.setColumnHeader("depositAmount", "Deposit Amount");
		table.setColumnHeader("tradeCost", "Trade Cost");
		

		table.addGeneratedColumn("id", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				DerivativeBalance elementData = (DerivativeBalance) itemId;
				if (elementData.getId() != null) {
					return new Label(elementData.getId().toString());
				} else
					return new Label();
			}
		});
		
		table.addGeneratedColumn("account", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				DerivativeBalance elementData = (DerivativeBalance) itemId;
				if (elementData.getAccount() != null) {
					return new Label(elementData.getAccount().getAccountName());
				} else
					return new Label();
			}
		});
		
		SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
		table.addGeneratedColumn("tradeDate", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				DerivativeBalance elementData = (DerivativeBalance) itemId;
				if (elementData.getTradeDate() != null) {
					return new Label(dateFormat.format(elementData.getTradeDate()));
				} else
					return new Label();
			}
		});

		table.addGeneratedColumn("balanceAmount", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				DerivativeBalance elementData = (DerivativeBalance) itemId;
				return new Label(NumberUtils.toString(elementData.getBalanceAmount(),true));
			}
		});
		
		table.addGeneratedColumn("realizedAmount", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				DerivativeBalance elementData = (DerivativeBalance) itemId;
				return new Label(NumberUtils.toString(elementData.getRealizedAmount(),true));
			}
		});
		
		table.addGeneratedColumn("unrealizedAmount", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				DerivativeBalance elementData = (DerivativeBalance) itemId;
				Button btn = new Button(NumberUtils.toString(elementData.getUnrealizedAmount(),true));
				btn.addStyleName("link erp-txt-blue");
				btn.addClickListener(e->{
					BrowseDerivativePositionWindow window = context.getBean(BrowseDerivativePositionWindow.class);
					window.initBrowseData(elementData);
					window.setWidth("1200px");
					UI.getCurrent().addWindow(window);
				});
				return btn;
			}
		});
		
		table.addGeneratedColumn("depositAmount", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				DerivativeBalance elementData = (DerivativeBalance) itemId;
				return new Label(NumberUtils.toString(elementData.getDepositAmount(),true));
			}
		});
		
		table.addGeneratedColumn("tradeCost", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				DerivativeBalance elementData = (DerivativeBalance) itemId;
				return new Label(NumberUtils.toString(elementData.getTradeCost(),true));
			}
		});
		
		table.setVisibleColumns("id", "tradeDate", "account", "balanceAmount", "realizedAmount", "unrealizedAmount", "depositAmount", "tradeCost");

		container.addAll(derivativeBalanceService.findAll());

		return table;
	}
	
	@Override
	public void enter(ViewChangeEvent event) {
		init();
	}

	@Override
	public String getPathName() {
		return "Derivative Balance list";
	}

	@Override
	public FontAwesome getPathIcon() {
		return FontAwesome.FILE_EXCEL_O;
	}

	@Override
	public String getViewName() {
		return DERIVATIVE_BALANCE_MANAGE_VIEW;
	}

	@Override
	public String getParentViewName() {
		return DerivativeView.DERIVATIVE_VIEW;
	}
}