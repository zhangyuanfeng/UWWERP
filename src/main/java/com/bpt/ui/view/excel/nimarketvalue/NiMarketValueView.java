package com.bpt.ui.view.excel.nimarketvalue;

import javax.annotation.PostConstruct;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.tepi.filtertable.paged.PagedFilterControlConfig;

import com.bpt.entity.Commodity;
import com.bpt.entity.CommodityMarketValue;
import com.bpt.service.CommodityMarketValueService;
import com.bpt.service.CommodityService;
import com.bpt.service.ContractresourceService;
import com.bpt.ui.component.ErpFilterGenerator;
import com.bpt.ui.component.ErpPagedFilterTable;
import com.bpt.ui.view.BaseView;
import com.bpt.ui.view.derivative.DerivativeView;
import com.bpt.ui.view.excel.ExcelView;
import com.constant.StringConstants;
import com.vaadin.navigator.ViewChangeListener.ViewChangeEvent;
import com.vaadin.server.FontAwesome;
import com.vaadin.spring.annotation.SpringView;
import com.vaadin.spring.annotation.UIScope;
import com.vaadin.ui.Alignment;
import com.vaadin.ui.Button;
import com.vaadin.ui.CustomComponent;
import com.vaadin.ui.TextField;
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
@SpringView(name = NiMarketValueView.NI_MARKET_VALUE_VIEW)
public class NiMarketValueView extends CustomComponent implements BaseView {

	public final static String NI_MARKET_VALUE_VIEW = "niMarketValueView";

	private ErpPagedFilterTable<IndexedContainer> pagedFilterTable;
	private BeanItemContainer<CommodityMarketValue> container;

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


	private void refreshData() {
		container.removeAllItems();
		container.addAll(commodityMarketValueService.findByMainQP("Ni"));
	}

	@SuppressWarnings("unchecked")
	private ErpPagedFilterTable<IndexedContainer> buildPagedFilterTable() {
		ErpPagedFilterTable<IndexedContainer> filterTable = context.getBean(ErpPagedFilterTable.class,
				"6b28122d-bf70-11e7-8868-125056be5fdf");
		filterTable.setWidth("100%");
		filterTable.setSizeFull();
		filterTable.setFilterBarVisible(true);

		ErpFilterGenerator filterGenerator = new ErpFilterGenerator();
		filterGenerator.setSelectFilterColumns("commodityType");
		filterTable.setFilterGenerator(filterGenerator);

		filterTable.addGeneratedColumn("action", new ColumnGenerator() {

			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				CommodityMarketValue response = (CommodityMarketValue) itemId;
				TextField editBtn = new TextField();
				editBtn.setValue(response.getPriceFormule()==null?"":response.getPriceFormule());
				editBtn.addValueChangeListener(e->{
					response.setPriceFormule(editBtn.getValue());
					commodityMarketValueService.save(response);
				});
				return editBtn;
			}
		});

		container = new BeanItemContainer<>(CommodityMarketValue.class);
		filterTable.setContainerDataSource(container);

		filterTable.setColumnHeader("commodityType", "资源类型");
		filterTable.setColumnHeader("lpQP", "价格类型");
		filterTable.setColumnHeader("action", "市值");

		filterTable.setVisibleColumns("commodityType","lpQP","action");

		return filterTable;
	}

	@Override
	public void enter(ViewChangeEvent event) {
		refreshData();
	}

	@Override
	public String getPathName() {
		return "Ni Market Value";
	}

	@Override
	public FontAwesome getPathIcon() {
		return FontAwesome.FILE_EXCEL_O;
	}

	@Override
	public String getViewName() {
		return NI_MARKET_VALUE_VIEW;
	}

	@Override
	public String getParentViewName() {
		return ExcelView.EXCEL_VIEW;
	}

}
