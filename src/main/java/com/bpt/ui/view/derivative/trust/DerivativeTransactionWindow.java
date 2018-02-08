package com.bpt.ui.view.derivative.trust;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.tepi.filtertable.paged.PagedFilterControlConfig;

import com.bpt.entity.DerivativeProduct;
import com.bpt.service.DerivativeProductService;
import com.bpt.service.DerivativeTransactionService;
import com.bpt.ui.component.ErpPagedFilterTable;
import com.bpt.ui.view.derivative.derivativeTransaction.DerivativeTransactionRequest;
import com.bpt.ui.view.derivative.derivativeTransaction.DerivativeTransactionResponse;
import com.bpt.ui.view.physical.Contract.ContractDetail;
import com.bpt.ui.view.physical.Contract.MainDetail.respondrequest.ContractRespond;
import com.constant.ItemEnum;
import com.vaadin.ui.Button;
import com.vaadin.ui.CssLayout;
import com.vaadin.ui.UI;
import com.vaadin.ui.Window;
import com.vaadin.v7.data.util.BeanItemContainer;
import com.vaadin.v7.data.util.IndexedContainer;
import com.vaadin.v7.ui.AbstractSelect.ItemCaptionMode;
import com.vaadin.v7.ui.Table.ColumnGenerator;
import com.vaadin.v7.ui.ComboBox;
import com.vaadin.v7.ui.DateField;
import com.vaadin.v7.ui.HorizontalLayout;
import com.vaadin.v7.ui.Label;
import com.vaadin.v7.ui.Table;
import com.vaadin.v7.ui.VerticalLayout;

public class DerivativeTransactionWindow extends Window {
	private static final long serialVersionUID = 1L;
	
	private DerivativeTransactionRequest derivativeTransactionRequest = new DerivativeTransactionRequest();
	
	@Autowired
	private DerivativeProductService derivativeProductService;
	@Autowired
	private DerivativeTransactionService derivativeTransactionService;
	
	private ApplicationContext context;
	
	private ComboBox productValue;
	private BeanItemContainer<DerivativeProduct> productContainer;
	private DateField tradeDateStartValue;
	private DateField tradeDateEndValue;
	
	private ErpPagedFilterTable<IndexedContainer> table;
	private BeanItemContainer<DerivativeTransactionResponse> container;

	public DerivativeTransactionWindow(@Autowired ApplicationContext context) {
		super();
		this.context = context;
		derivativeProductService = context.getBean(DerivativeProductService.class);
		derivativeTransactionService = context.getBean(DerivativeTransactionService.class);
		initUI();
	}
	
	private void initUI() {
		center();
		setModal(true);
		setCaption("Derivative Transaction List");
		setSizeFull();

		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.setSpacing(true);
		mainLayout.addStyleName("erp-box-block");
		mainLayout.setSizeFull();
		setContent(mainLayout);
		
		CssLayout actionLayout = actionLayout();
		mainLayout.addComponent(actionLayout);
		
		table = buildPagedFilterTable();
		mainLayout.addComponent(table);
		mainLayout.addComponent(table.createControls(new PagedFilterControlConfig()));
		mainLayout.setExpandRatio(table, 1.0f);
	}
	
	private CssLayout actionLayout() {

		CssLayout actionLayout = new CssLayout();
		actionLayout.setWidth("100%");
		
		Button export = new Button("刷新");
		actionLayout.addComponent(export);
		export.addStyleName("erp-btn erp-primary erp-pull-right erp-mr-5");
		
		tradeDateEndValue = new DateField();
		actionLayout.addComponent(tradeDateEndValue);
		tradeDateEndValue.setDateFormat("yyyy-MM-dd");
		tradeDateEndValue.addStyleName("erp-pull-right erp-mr-10");

		Label toLabel = new Label("-");
		toLabel.setWidth("");
		toLabel.addStyleName("erp-pull-right erp-mr-10");
		actionLayout.addComponent(toLabel);
		
		tradeDateStartValue = new DateField();
		actionLayout.addComponent(tradeDateStartValue);
		tradeDateStartValue.setDateFormat("yyyy-MM-dd");
		tradeDateStartValue.addStyleName("erp-pull-right");
		
		Label tradeDateLabel = new Label("Trade Date:");
		tradeDateLabel.setWidth("");
		tradeDateLabel.addStyleName("erp-pull-right");
		actionLayout.addComponent(tradeDateLabel);
		
		productContainer = new BeanItemContainer<DerivativeProduct>(DerivativeProduct.class);
		
		productValue = new ComboBox();
		actionLayout.addComponent(productValue);
		productValue.addStyleName("erp-pull-right erp-mr-10");
		productValue.setImmediate(true);
		productValue.setContainerDataSource(productContainer);
		productValue.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		productValue.setItemCaptionPropertyId("productName");
		
		Label productLabel = new Label("Product:");
		productLabel.setWidth("");
		productLabel.addStyleName("erp-pull-right");
		actionLayout.addComponent(productLabel);
		
		export.addClickListener(e -> {
			derivativeTransactionRequest.setProductId(null);
			if (productValue.getValue() != null) {
				DerivativeProduct product = (DerivativeProduct) productValue.getValue();
				
				derivativeTransactionRequest.setProductId(product.getId());
			}
			
			derivativeTransactionRequest.setTradeDateStart(null);
			if (tradeDateStartValue.getValue() != null) {
				derivativeTransactionRequest.setTradeDateStart(tradeDateStartValue.getValue());
			}
			
			derivativeTransactionRequest.setTradeDateEnd(null);
			if (tradeDateEndValue.getValue() != null) {
				derivativeTransactionRequest.setTradeDateEnd(tradeDateEndValue.getValue());
			}
			
			refresh();
		});
		
		return actionLayout;
	}
	
	private ErpPagedFilterTable<IndexedContainer> buildPagedFilterTable() {

		table = context.getBean(ErpPagedFilterTable.class, "17d8b2a7-775b-4eb0-ac5a-21064413b4a9", DerivativeTransactionResponse.class);
		table.setWidth("100%");
		table.setSizeFull();
		table.setFilterBarVisible(true);
		
		container = new BeanItemContainer<>(DerivativeTransactionResponse.class);
		table.setContainerDataSource(container);


		table.setColumnHeader("productName", "Product Name");
		table.setColumnHeader("tradeType", "Trading Type");
		table.setColumnHeader("lot", "Trading Lot");
		table.setColumnHeader("price", "Trading Price");
		table.setColumnHeader("totalprice", "Total Price");
		table.setColumnHeader("tradeDate", "Trading Time");
		
		table.addGeneratedColumn("totalprice", new ColumnGenerator() {
			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				DerivativeTransactionResponse respond = (DerivativeTransactionResponse) itemId;
				DerivativeProduct product = derivativeProductService.findByCode(respond.getProductCode());	
				BigDecimal total = new BigDecimal(0);
				total = new BigDecimal(respond.getLot()).multiply(respond.getPrice()).multiply(new BigDecimal(product.getLotVolume()));
				return total;
			}
		});
		
		table.setVisibleColumns("productName", "tradeDate","tradeType", "price","totalprice", "lot");

		return table;
	}
	
	public void initData(Date tradeDate, Integer account, Integer futureGroup, Integer product) {
		derivativeTransactionRequest.setAccountId(account);
		derivativeTransactionRequest.setFutureGroupId(futureGroup);
		derivativeTransactionRequest.setProductId(product);
		derivativeTransactionRequest.setTradeDateEnd(tradeDate);
		
		productContainer.removeAllItems();
		productContainer.addAll(derivativeProductService.findByFutureGroup(futureGroup));
		
		if (product != null) {
			DerivativeProduct derivativeProduct = derivativeProductService.findById(product);
			if (derivativeProduct != null) {
				productValue.setValue(derivativeProduct);
			}
		}
		
		productValue.setReadOnly(product != null);
		
		tradeDateEndValue.setValue(tradeDate);
		
		refresh();
	}
	
	public void refresh() {
		container.removeAllItems();
		container.addAll(derivativeTransactionService.findDerivativeTransactionBySql(derivativeTransactionRequest));
	}
}
