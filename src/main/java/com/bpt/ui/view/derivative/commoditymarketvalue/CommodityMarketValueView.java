package com.bpt.ui.view.derivative.commoditymarketvalue;

import javax.annotation.PostConstruct;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.tepi.filtertable.paged.PagedFilterControlConfig;

import com.bpt.entity.Commodity;
import com.bpt.service.CommodityMarketValueService;
import com.bpt.service.CommodityService;
import com.bpt.service.ContractresourceService;
import com.bpt.ui.component.ErpFilterGenerator;
import com.bpt.ui.component.ErpPagedFilterTable;
import com.bpt.ui.view.BaseView;
import com.bpt.ui.view.derivative.DerivativeView;
import com.constant.StringConstants;
import com.vaadin.navigator.ViewChangeListener.ViewChangeEvent;
import com.vaadin.server.FontAwesome;
import com.vaadin.spring.annotation.SpringView;
import com.vaadin.spring.annotation.UIScope;
import com.vaadin.ui.Alignment;
import com.vaadin.ui.Button;
import com.vaadin.ui.CustomComponent;
import com.vaadin.ui.UI;
import com.vaadin.ui.Window;
import com.vaadin.ui.Window.CloseEvent;
import com.vaadin.ui.Window.CloseListener;
import com.vaadin.v7.data.util.BeanItemContainer;
import com.vaadin.v7.data.util.IndexedContainer;
import com.vaadin.v7.ui.ComboBox;
import com.vaadin.v7.ui.HorizontalLayout;
import com.vaadin.v7.ui.Label;
import com.vaadin.v7.ui.Table;
import com.vaadin.v7.ui.Table.ColumnGenerator;
import com.vaadin.v7.ui.VerticalLayout;
import com.vaadin.v7.ui.AbstractSelect.ItemCaptionMode;

@SuppressWarnings("serial")
@UIScope
@SpringView(name = CommodityMarketValueView.COMMODITY_MARKET_VALUE_VIEW)
public class CommodityMarketValueView extends CustomComponent implements BaseView {

	public final static String COMMODITY_MARKET_VALUE_VIEW = "commodityMarketValueView";

	private ErpPagedFilterTable<IndexedContainer> pagedFilterTable;
	private BeanItemContainer<CommodityMarketValueResponse> container;
	private Button searchBtn;
	private ComboBox commodityValue;
	private BeanItemContainer<Commodity> commodityContainer;

	private CommodityMarketValueRequest commodityMarketValueRequest = new CommodityMarketValueRequest();

	@Autowired
	private ApplicationContext context;
	@Autowired
	private CommodityService commodityService;
	@Autowired
	private CommodityMarketValueService commodityMarketValueService;
	@Autowired
	private ContractresourceService contractresourceService;

	@PostConstruct
	private void init() {
		initUI();
	}

	private void initUI() {
		setSizeFull();

		// 主布局
		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.addStyleName("erp-box-block");
		mainLayout.setSizeFull();
		mainLayout.setSpacing(true);
		setCompositionRoot(mainLayout);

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

	}

	private HorizontalLayout buildBarlayout() {
		HorizontalLayout barlayout = new HorizontalLayout();
		barlayout.setSpacing(true);

		// 按照商品搜索
		Label dateLabel = new Label("Commodity:");
		dateLabel.setStyleName("erp-form-label");
		barlayout.addComponent(dateLabel);

		commodityContainer = new BeanItemContainer<>(Commodity.class);
		commodityContainer.addAll(commodityService.findAll());

		commodityValue = new ComboBox();
		commodityValue.addStyleName("erp-form-control");
		commodityValue.setImmediate(true);
		commodityValue.setContainerDataSource(commodityContainer);
		commodityValue.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		commodityValue.setItemCaptionPropertyId("name");
		barlayout.addComponent(commodityValue);

		// Search
		searchBtn = new Button("Search");
		searchBtn.setWidth("120px");
		searchBtn.addStyleName("erp-btn erp-primary");
		barlayout.addComponent(searchBtn);
		barlayout.setComponentAlignment(searchBtn, Alignment.MIDDLE_CENTER);
		searchBtn.addClickListener((e) -> {
			if (commodityValue.getValue() != null)
				commodityMarketValueRequest.setCommodity((Commodity) commodityValue.getValue());
			else
				commodityMarketValueRequest.setCommodity(null);

			refreshData();
		});
		
		// Search
		Button sumulateBtn = new Button("Run Simulate");
		sumulateBtn.setWidth("120px");
		sumulateBtn.addStyleName("erp-btn erp-primary");
		barlayout.addComponent(sumulateBtn);
		barlayout.setComponentAlignment(sumulateBtn, Alignment.MIDDLE_CENTER);
		sumulateBtn.addClickListener((e) -> {
			contractresourceService.resourceMktPrice();
		});

		return barlayout;
	}

	private void refreshData() {
		container.removeAllItems();
		container.addAll(commodityMarketValueService.findByCommodityMarketValueRequest(commodityMarketValueRequest));
	}

	@SuppressWarnings("unchecked")
	private ErpPagedFilterTable<IndexedContainer> buildPagedFilterTable() {
		ErpPagedFilterTable<IndexedContainer> filterTable = context.getBean(ErpPagedFilterTable.class,
				"6b28122d-bf70-11e7-8868-005056be5fdf");
		filterTable.setWidth("100%");
		filterTable.setSizeFull();
		filterTable.setFilterBarVisible(true);

		ErpFilterGenerator filterGenerator = new ErpFilterGenerator();
		filterGenerator.setSelectFilterColumns("commodityName");
		filterTable.setFilterGenerator(filterGenerator);

		filterTable.addGeneratedColumn("action", new ColumnGenerator() {

			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				CommodityMarketValueResponse response = (CommodityMarketValueResponse) itemId;
				Button editBtn = new Button("Edit");
				editBtn.addStyleName("link");
				editBtn.addClickListener((e) -> {
					CommodityMarketValueWindow window = context.getBean(CommodityMarketValueWindow.class);
					window.initData(commodityMarketValueService.findById(response.getId()));
					window.addCloseListener(new CloseListener() {
						@Override
						public void windowClose(CloseEvent e) {
							refreshData();
						}
					});
					UI.getCurrent().addWindow(window);
				});

				return editBtn;
			}
		});

		container = new BeanItemContainer<>(CommodityMarketValueResponse.class);
		filterTable.setContainerDataSource(container);

		filterTable.setColumnHeader("commodityName", "Commodity Name");
		filterTable.setColumnHeader("commodityCNName", "Commodity CN");
		filterTable.setColumnHeader("priceFormule", "Price Formule");
		filterTable.setColumnHeader("premium", "Premium");
		filterTable.setColumnHeader("discount", "Discount");
		filterTable.setColumnHeader("lpDiscount", "LP Discount");
		filterTable.setColumnHeader("mainQP", "Main QP");
		filterTable.setColumnHeader("lpQP", "LP QP");
		filterTable.setColumnHeader("rmbPrice", "人民币市值");
		filterTable.setColumnHeader("action", StringConstants.ACTION);

		filterTable.setVisibleColumns("commodityName","commodityCNName", "priceFormule", "premium", "discount", "lpDiscount", "mainQP",
				"lpQP","rmbPrice", "action");

		return filterTable;
	}

	@Override
	public void enter(ViewChangeEvent event) {
		refreshData();
	}

	@Override
	public String getPathName() {
		return "Commodity Market Value";
	}

	@Override
	public FontAwesome getPathIcon() {
		return FontAwesome.FILE_EXCEL_O;
	}

	@Override
	public String getViewName() {
		return COMMODITY_MARKET_VALUE_VIEW;
	}

	@Override
	public String getParentViewName() {
		return DerivativeView.DERIVATIVE_VIEW;
	}

}
