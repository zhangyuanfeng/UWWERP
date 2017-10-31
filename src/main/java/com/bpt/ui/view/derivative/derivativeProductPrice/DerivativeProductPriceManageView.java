package com.bpt.ui.view.derivative.derivativeProductPrice;

import java.util.List;

import javax.annotation.PostConstruct;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.tepi.filtertable.paged.PagedFilterControlConfig;

import com.bpt.entity.DerivativeProduct;
import com.bpt.entity.DerivativeProductPrice;
import com.bpt.service.DerivativeProductPriceService;
import com.bpt.service.DerivativeProductService;
import com.bpt.ui.component.ErpFilterGenerator;
import com.bpt.ui.component.ErpPagedFilterTable;
import com.bpt.ui.view.BaseView;
import com.bpt.ui.view.derivative.DerivativeView;
import com.bpt.ui.view.derivative.derivativeProductPrice.search.DerivativeProductPriceRequest;
import com.bpt.ui.view.derivative.derivativeProductPrice.search.DerivativeProductPriceResponse;
import com.constant.ItemEnum;
import com.vaadin.navigator.ViewChangeListener.ViewChangeEvent;
import com.vaadin.server.FontAwesome;
import com.vaadin.spring.annotation.SpringView;
import com.vaadin.spring.annotation.UIScope;
import com.vaadin.ui.Button;
import com.vaadin.ui.CustomComponent;
import com.vaadin.v7.data.util.BeanItemContainer;
import com.vaadin.v7.data.util.IndexedContainer;
import com.vaadin.v7.shared.ui.datefield.Resolution;
import com.vaadin.v7.ui.AbstractSelect.ItemCaptionMode;
import com.vaadin.v7.ui.ComboBox;
import com.vaadin.v7.ui.DateField;
import com.vaadin.v7.ui.HorizontalLayout;
import com.vaadin.v7.ui.Label;
import com.vaadin.v7.ui.Table;
import com.vaadin.v7.ui.Table.ColumnGenerator;
import com.vaadin.v7.ui.VerticalLayout;

@SuppressWarnings("serial")
@UIScope
@SpringView(name = DerivativeProductPriceManageView.DERIVATIVE_PRODUCT_PRICE_MANAGE_VIEW)
public class DerivativeProductPriceManageView extends CustomComponent implements BaseView {

	public final static String DERIVATIVE_PRODUCT_PRICE_MANAGE_VIEW = "DerivativeProductPriceView";
	
	@Autowired
	private DerivativeProductService derivativeProductService;
	@Autowired
	private DerivativeProductPriceService derivativeProductPriceService;
	
	@Autowired
	private ApplicationContext context;
	
	private DerivativeProductPriceRequest productPriceRequest = new DerivativeProductPriceRequest();
	
	private DateField startDateValue;
	private DateField endDateValue;
	private ComboBox productValue;
	private BeanItemContainer<DerivativeProduct> productContainer;
	private Button searchBtn;
	
	private BeanItemContainer<DerivativeProductPriceResponse> container;
	private ErpPagedFilterTable<IndexedContainer> pagedFilterTable;
	
	@PostConstruct
	private void init() {
		initUI();
		initEvent();
	}
	
	private void initUI() {
		// 主布局
		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.addStyleName("erp-box-block");
		mainLayout.setSizeFull();
		mainLayout.setSpacing(true);
		
		// 工具条布局
		HorizontalLayout barlayout = buildBarlayout();
		mainLayout.addComponent(barlayout);

		// 表格数据布局
		VerticalLayout contentLayout = new VerticalLayout();
		mainLayout.addComponent(contentLayout);
		mainLayout.setExpandRatio(contentLayout, 1f);
		contentLayout.setSizeFull();
		contentLayout.setSpacing(true);
		contentLayout.setMargin(true);

		pagedFilterTable = buildPagedFilterTable();
		contentLayout.addComponent(pagedFilterTable);
		contentLayout.setExpandRatio(pagedFilterTable, 1.0f);
		contentLayout.addComponent(pagedFilterTable.createControls(new PagedFilterControlConfig()));
		contentLayout.setExpandRatio(pagedFilterTable, 1.0f);

		setSizeFull();
		setCompositionRoot(mainLayout);
	}
	
	private HorizontalLayout buildBarlayout() {
		HorizontalLayout barlayout = new HorizontalLayout();

		// 按照起止时间段搜索
		Label dateLabel = new Label("Date:");
		dateLabel.setStyleName("erp-form-label");
		barlayout.addComponent(dateLabel);
		startDateValue = new DateField();
		startDateValue.setResolution(Resolution.MONTH);
		startDateValue.addStyleName("erp-form-control");
		startDateValue.setWidth("120px");
		startDateValue.setDateFormat("yyyy-MM-dd");
		barlayout.addComponent(startDateValue);
		
		Label toLabel = new Label("--");
		toLabel.setStyleName("erp-form-label ");
		barlayout.addComponent(toLabel);

		endDateValue = new DateField();
		endDateValue.setResolution(Resolution.MONTH);
		endDateValue.addStyleName("erp-form-control");
		endDateValue.setWidth("120px");
		endDateValue.setDateFormat("yyyy-MM-dd");
		barlayout.addComponent(endDateValue);
		
		productContainer = new BeanItemContainer<DerivativeProduct>(DerivativeProduct.class);
		
		List<DerivativeProduct> productList = 
				derivativeProductService.findByProductTypeId(ItemEnum.getInstance().DERIVATIVE_PRODUCT_TYPE.getId());
		productContainer.addAll(productList);
		
		Label productLabel = new Label("Product:");
		productLabel.setStyleName("erp-form-label");
		productValue = new ComboBox();
		productValue.addStyleName("erp-form-control");
		productValue.setImmediate(true);
		productValue.setContainerDataSource(productContainer);
		productValue.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		productValue.setItemCaptionPropertyId("productName");
		barlayout.addComponent(productValue);
		
		//Search
		searchBtn = new Button("Search");
		searchBtn.setWidth("120px");
		searchBtn.addStyleName("erp-form-control");
		barlayout.addComponent(searchBtn);
		
		return barlayout;
	}
	
	@SuppressWarnings("unchecked")
	private ErpPagedFilterTable<IndexedContainer> buildPagedFilterTable() {
		ErpPagedFilterTable<IndexedContainer> filterTable = 
				context.getBean(ErpPagedFilterTable.class, "edbb7b9c-b544-11e7-8868-005056be5fdf");
		filterTable.setWidth("100%");
		filterTable.setSizeFull();
		filterTable.setFilterBarVisible(true);

		ErpFilterGenerator filterGenerator = new ErpFilterGenerator();
		filterGenerator.setSelectFilterColumns("productCode", "productName");
		filterTable.setFilterGenerator(filterGenerator);

		container = new BeanItemContainer<DerivativeProductPriceResponse>(DerivativeProductPriceResponse.class);
		filterTable.setContainerDataSource(container);

		filterTable.setColumnHeader("tradeDate", "交易日期");
		filterTable.setColumnHeader("productCode", "产品代码");
		filterTable.setColumnHeader("productName", "产品名");
		filterTable.setColumnHeader("closePrice", "收盘价");
		filterTable.setColumnHeader("settlementPrice", "结算价");

		filterTable.setVisibleColumns("tradeDate", "productCode","productName", "closePrice", "settlementPrice");
		
		return filterTable;
	}
	
	private void initEvent() {
		searchBtn.addClickListener(e -> {
			productPriceRequest.setTradeDateStart(startDateValue.getValue());
			
			productPriceRequest.setTradeDateEnd(endDateValue.getValue());
			
			if (productValue.getValue() == null)
				productPriceRequest.setProduct(null);
			else
				
			productPriceRequest.setProduct((DerivativeProduct) productValue.getValue());
			
			refresh();
		});
	}
	
	@Override
	public void enter(ViewChangeEvent event) {
		refresh();
	}
	
	public void refresh() {
		container.removeAllItems();
		container.addAll(derivativeProductPriceService.findDerivativeProductPriceBySql(productPriceRequest));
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