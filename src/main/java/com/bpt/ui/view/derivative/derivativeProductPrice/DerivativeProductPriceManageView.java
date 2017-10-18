package com.bpt.ui.view.derivative.derivativeProductPrice;

import java.text.SimpleDateFormat;

import javax.annotation.PostConstruct;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;

import com.bpt.entity.DerivativeBalance;
import com.bpt.entity.DerivativeProductPrice;
import com.bpt.service.DerivativeProductPriceService;
import com.bpt.ui.view.BaseView;
import com.bpt.ui.view.derivative.DerivativeView;
import com.bpt.ui.view.derivative.derivativeBalance.BrowseDerivativePositionWindow;
import com.bpt.util.NumberUtils;
import com.vaadin.navigator.ViewChangeListener.ViewChangeEvent;
import com.vaadin.server.FontAwesome;
import com.vaadin.spring.annotation.SpringView;
import com.vaadin.spring.annotation.UIScope;
import com.vaadin.ui.Button;
import com.vaadin.ui.CustomComponent;
import com.vaadin.ui.UI;
import com.vaadin.v7.data.util.BeanItemContainer;
import com.vaadin.v7.ui.Label;
import com.vaadin.v7.ui.Table;
import com.vaadin.v7.ui.Table.ColumnGenerator;
import com.vaadin.v7.ui.VerticalLayout;

@SuppressWarnings("serial")
@UIScope
@SpringView(name = DerivativeProductPriceManageView.DERIVATIVE_PRODUCT_PRICE_MANAGE_VIEW)
public class DerivativeProductPriceManageView extends CustomComponent implements BaseView {

	public final static String DERIVATIVE_PRODUCT_PRICE_MANAGE_VIEW = "DerivativeProductPriceView";
	
	private BeanItemContainer<DerivativeProductPrice> container;
	
	@Autowired
	private DerivativeProductPriceService derivativeProductPriceService;
	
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

		container = new BeanItemContainer<DerivativeProductPrice>(DerivativeProductPrice.class);
		container.removeAllItems();
		
		table.setContainerDataSource(container);
		// 表格样式
		table.addStyleName("erp-table erp-table-striped");

		table.setSelectable(true);

		table.setColumnHeader("id", "ID");
		table.setColumnHeader("tradeDate", "Trading Date");
		table.setColumnHeader("productCode", "Product Name");
		table.setColumnHeader("closePrice", "Close Price");
		table.setColumnHeader("settlementPrice", "Settlement Price");

		table.addGeneratedColumn("id", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				DerivativeProductPrice elementData = (DerivativeProductPrice) itemId;
				if (elementData.getId() != null) {
					return new Label(elementData.getId().toString());
				} else
					return new Label();
			}
		});
		
		SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
		table.addGeneratedColumn("tradeDate", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				DerivativeProductPrice elementData = (DerivativeProductPrice) itemId;
				if (elementData.getTradeDate() != null) {
					return new Label(dateFormat.format(elementData.getTradeDate()));
				} else
					return new Label();
			}
		});

		table.addGeneratedColumn("productCode", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				DerivativeProductPrice elementData = (DerivativeProductPrice) itemId;
				return new Label(elementData.getProduct().getProductCode());
			}
		});
		
		table.addGeneratedColumn("closePrice", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				DerivativeProductPrice elementData = (DerivativeProductPrice) itemId;
				return new Label(NumberUtils.toString(elementData.getClosePrice(), true));
			}
		});
		
		table.addGeneratedColumn("settlementPrice", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {DerivativeProductPrice elementData = (DerivativeProductPrice) itemId;
			return new Label(NumberUtils.toString(elementData.getSettlementPrice(), true));}
		});
		
		table.setVisibleColumns("id", "tradeDate", "productCode", "closePrice", "settlementPrice");

		container.addAll(derivativeProductPriceService.findAll());

		return table;
	}
	
	@Override
	public void enter(ViewChangeEvent event) {
		init();
	}

	@Override
	public String getPathName() {
		return "Derivative Product Price list";
	}

	@Override
	public FontAwesome getPathIcon() {
		return FontAwesome.FILE_EXCEL_O;
	}

	@Override
	public String getViewName() {
		return DERIVATIVE_PRODUCT_PRICE_MANAGE_VIEW;
	}

	@Override
	public String getParentViewName() {
		return DerivativeView.DERIVATIVE_VIEW;
	}
}