package com.bpt.ui.view.derivative.derivativeBalance;

import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.List;

import javax.annotation.PostConstruct;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import com.bpt.configure.FtpSource;
import com.bpt.entity.ContractCost;
import com.bpt.entity.ContractEventFile;
import com.bpt.entity.Contractresource;
import com.bpt.entity.DerivativeBalance;
import com.bpt.entity.DerivativePosition;
import com.bpt.entity.DerivativeProductPrice;
import com.bpt.service.ContractEventFileService;
import com.bpt.service.DerivativePositionService;
import com.bpt.service.DerivativeProductPriceService;
import com.bpt.util.FormatUtil;
import com.bpt.util.NumberUtils;
import com.constant.StringConstants;
import com.vaadin.data.util.BeanItemContainer;
import com.vaadin.server.FileDownloader;
import com.vaadin.server.FontAwesome;
import com.vaadin.server.StreamResource;
import com.vaadin.ui.Alignment;
import com.vaadin.ui.Button;
import com.vaadin.ui.GridLayout;
import com.vaadin.ui.HorizontalLayout;
import com.vaadin.ui.Label;
import com.vaadin.ui.Table;
import com.vaadin.ui.Table.ColumnGenerator;
import com.vaadin.ui.VerticalLayout;
import com.vaadin.ui.Window;

@Component
@Scope("prototype")
@SuppressWarnings("serial")
public class BrowseDerivativePositionWindow extends Window {

	private BeanItemContainer<DerivativePosition> container;

	@Autowired
	private DerivativePositionService derivativePositionService;
	@Autowired
	private DerivativeProductPriceService derivativeProductPriceService;

	@PostConstruct
	private void initMethod() {
		center();
		initUI();
	}

	private void initUI() {
		// setWidth("1000px");
		setModal(true);
		center();
		// 垂直布局放在Panel中
		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.addStyleName("erp-p-15 erp-componentAutoWidth erp-scrollable-y");
		mainLayout.setSpacing(true);
		mainLayout.setMargin(true);
		setContent(mainLayout);
		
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

	}

	private Table buildTable() {

		Table table = new Table();

		container = new BeanItemContainer<DerivativePosition>(DerivativePosition.class);
		container.removeAllItems();
		
		table.setContainerDataSource(container);
		// 表格样式
		table.addStyleName("erp-table erp-table-striped");

		table.setSelectable(true);

		table.setColumnHeader("id", "ID");
		table.setColumnHeader("tradeDate", "Trading Date");
		table.setColumnHeader("account", "Account");
		table.setColumnHeader("productCode", "Product Name");
		table.setColumnHeader("lot", "Balance Lots");
		table.setColumnHeader("closePrice", "Close Price");
		table.setColumnHeader("value", "Market Value");

		table.addGeneratedColumn("id", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				DerivativePosition elementData = (DerivativePosition) itemId;
				if (elementData.getId() != null) {
					return new Label(elementData.getId().toString());
				} else
					return new Label();
			}
		});
		
		table.addGeneratedColumn("account", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				DerivativePosition elementData = (DerivativePosition) itemId;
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
				DerivativePosition elementData = (DerivativePosition) itemId;
				if (elementData.getTradeDate() != null) {
					return new Label(dateFormat.format(elementData.getTradeDate()));
				} else
					return new Label();
			}
		});

		
		table.addGeneratedColumn("productCode", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				DerivativePosition elementData = (DerivativePosition) itemId;
				return new Label(elementData.getProduct().getProductCode());
			}
		});
		
		table.addGeneratedColumn("closePrice", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				DerivativePosition elementData = (DerivativePosition) itemId;
				DerivativeProductPrice closePrice = derivativeProductPriceService.findByProductAndTradeDate(elementData.getProduct(), elementData.getTradeDate());
				return new Label(closePrice.getClosePrice().toString());
			}
		});
		
		table.addGeneratedColumn("value", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				DerivativePosition elementData = (DerivativePosition) itemId;
				DerivativeProductPrice closePrice = derivativeProductPriceService.findByProductAndTradeDate(elementData.getProduct(), elementData.getTradeDate());
				BigDecimal value = closePrice.getClosePrice().multiply(new BigDecimal(elementData.getLot())).multiply(new BigDecimal(elementData.getProduct().getLotVolume()));
				return new Label(NumberUtils.numberToString(value, true));
			}
		});
		
		table.addGeneratedColumn("lot", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				DerivativePosition elementData = (DerivativePosition) itemId;
				return new Label(elementData.getLot().toString());
			}
		});
		
		table.setVisibleColumns("id", "tradeDate", "account", "productCode", "lot", "closePrice" , "value" );

		return table;
	}
	
	public void initBrowseData(DerivativeBalance derivativeBalance) {
		container.removeAllItems();
		container.addAll(derivativePositionService.findByAccountAndTradeDate(derivativeBalance.getAccount(), derivativeBalance.getTradeDate()));
	}
}
