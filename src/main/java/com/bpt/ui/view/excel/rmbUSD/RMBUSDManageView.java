package com.bpt.ui.view.excel.rmbUSD;

import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.List;

import javax.annotation.PostConstruct;

import org.springframework.beans.factory.annotation.Autowired;

import com.bpt.service.RMBUSDSearchService;
import com.bpt.ui.component.BigDecimalLabel;
import com.bpt.ui.view.BaseView;
import com.bpt.ui.view.excel.ExcelView;
import com.bpt.ui.view.excel.rmbUSD.search.RMBUSDRequest;
import com.bpt.ui.view.excel.rmbUSD.search.RMBUSDResponse;
import com.vaadin.navigator.ViewChangeListener.ViewChangeEvent;
import com.vaadin.server.FontAwesome;
import com.vaadin.spring.annotation.SpringView;
import com.vaadin.spring.annotation.UIScope;
import com.vaadin.ui.Button;
import com.vaadin.ui.CustomComponent;
import com.vaadin.v7.data.util.BeanItemContainer;
import com.vaadin.v7.shared.ui.datefield.Resolution;
import com.vaadin.v7.shared.ui.label.ContentMode;
import com.vaadin.v7.ui.DateField;
import com.vaadin.v7.ui.HorizontalLayout;
import com.vaadin.v7.ui.Label;
import com.vaadin.v7.ui.Table;
import com.vaadin.v7.ui.Table.ColumnGenerator;
import com.vaadin.v7.ui.VerticalLayout;

@SuppressWarnings("serial")
@UIScope
@SpringView(name = RMBUSDManageView.RMB_USD_EXCEL_MANAGE_VIEW)
public class RMBUSDManageView extends CustomComponent implements BaseView {

	public final static String RMB_USD_EXCEL_MANAGE_VIEW = "rmbUSDManageView";

	private BeanItemContainer<RMBUSDResponse> container;

	private Button searchBtn;
	private DateField startDateValue;
	private DateField endDateValue;
	private Label dateLabel;
	private Label toLabel;
	
	@Autowired
	private RMBUSDSearchService rmbUSDSearchService;
	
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
		setCompositionRoot(mainLayout);

		// 工具条布局
		HorizontalLayout barlayout = new HorizontalLayout();
		mainLayout.addComponent(barlayout);

		// 按照起止时间段搜索
		dateLabel = new Label("Date:");
		dateLabel.setStyleName("erp-form-label");
		barlayout.addComponent(dateLabel);
		startDateValue = new DateField();
		startDateValue.setResolution(Resolution.MONTH);
		startDateValue.addStyleName("erp-form-control");
		startDateValue.setWidth("120px");
		startDateValue.setDateFormat("yyyy-MM");
		barlayout.addComponent(startDateValue);
		
		toLabel = new Label("--");
		toLabel.setStyleName("erp-form-label ");
		barlayout.addComponent(toLabel);

		endDateValue = new DateField();
		endDateValue.setResolution(Resolution.MONTH);
		endDateValue.addStyleName("erp-form-control");
		endDateValue.setWidth("120px");
		endDateValue.setDateFormat("yyyy-MM");
		barlayout.addComponent(endDateValue);
		
		//Search
		searchBtn = new Button("Search");
		searchBtn.setWidth("120px");
		searchBtn.addStyleName("erp-form-control");
		barlayout.addComponent(searchBtn);
		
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

	private void initEvent() {
		searchBtn.addClickListener(e -> {
			RMBUSDRequest request = new RMBUSDRequest();
			
			if(startDateValue.getValue() != null){
				request.setDateStart(startDateValue.getValue());
			}
			if(endDateValue.getValue() != null){
				request.setDateEnd(endDateValue.getValue());
			}
			
			// 搜索结果列表
			List<RMBUSDResponse> rmbUSDList = rmbUSDSearchService.findRMBUSDBySql(request);
			updateRMBUSD(rmbUSDList);
		});
	}
	
	private void updateRMBUSD(List<RMBUSDResponse> rmbUSDList){
		container.removeAllItems();
		
		int i = 0;
		for (RMBUSDResponse response : rmbUSDList) {
			if (i == 0) {
				i ++;
				continue;
			}
			
			RMBUSDResponse tmp = rmbUSDList.get(i - 1);
			
			BigDecimal variety = response.getMiddleRate().subtract(tmp.getMiddleRate());
			BigDecimal safeVariety = response.getSafeMiddleRate().subtract(tmp.getSafeMiddleRate());
			
			response.setVariety(variety);
			response.setSafeVariety(safeVariety);
			
			i ++;
		}
		
		container.addAll(rmbUSDList);
	}

	private Table buildTable() {

		Table table = new Table();

		container = new BeanItemContainer<RMBUSDResponse>(RMBUSDResponse.class);
		table.setContainerDataSource(container);
		// 表格样式
		table.addStyleName("erp-table erp-table-striped");

		table.setSelectable(true);

		table.setColumnHeader("id", "ID");
		table.setColumnHeader("date", "Date");
		table.setColumnHeader("buyingRate", "Buying Rate");
		table.setColumnHeader("sellingRate", "Selling Rate");
		table.setColumnHeader("middleRate", "Middle Rate");
		table.setColumnHeader("variety", "Variety");
		table.setColumnHeader("safeMiddleRate", "SAFE Middle Rate");
		table.setColumnHeader("safeVariety", "SAFE Variety");

		SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
		table.addGeneratedColumn("date", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				RMBUSDResponse elementData = (RMBUSDResponse) itemId;
				if (elementData.getDate() != null) {
					return new Label(sdf.format(elementData.getDate()));
				} else
					return new Label();
			}
		});

		table.addGeneratedColumn("buyingRate", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				RMBUSDResponse elementData = (RMBUSDResponse) itemId;
				return new BigDecimalLabel(elementData.getBuyingRate(), 2, true);
			}
		});
		
		table.addGeneratedColumn("sellingRate", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				RMBUSDResponse elementData = (RMBUSDResponse) itemId;
				return new BigDecimalLabel(elementData.getSellingRate(), 2, true);
			}
		});
		
		table.addGeneratedColumn("middleRate", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				RMBUSDResponse elementData = (RMBUSDResponse) itemId;
				return new BigDecimalLabel(elementData.getMiddleRate(), 2, true);
			}
		});
		
		table.addGeneratedColumn("variety", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				RMBUSDResponse elementData = (RMBUSDResponse) itemId;
				
				HorizontalLayout operationLayout = new HorizontalLayout();
				
				if (elementData.getVariety() == null) 
					return operationLayout;
				
				Label label = new Label();
				label.setContentMode(ContentMode.HTML);
				label.setWidth("20px");
				if (elementData.getVariety().compareTo(new BigDecimal(0)) > 0)
					label.setValue("<span class=\"erp-txt-green\">↑</span>");
				else if (elementData.getVariety().compareTo(new BigDecimal(0)) < 0)
					label.setValue("<span class=\"erp-txt-red\">↓</span>");
				else 
					label.setValue("<span class=\"erp-txt-orange\">→</span>");
				
				BigDecimalLabel dataLabel = new BigDecimalLabel(elementData.getVariety(), 2, true);
				
				operationLayout.addComponents(label, dataLabel);
						
				return operationLayout;
			}
		});
		
		table.addGeneratedColumn("safeMiddleRate", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				RMBUSDResponse elementData = (RMBUSDResponse) itemId;
				return new BigDecimalLabel(elementData.getSafeMiddleRate(), 2, true);
			}
		});
		
		table.addGeneratedColumn("safeVariety", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				RMBUSDResponse elementData = (RMBUSDResponse) itemId;

				HorizontalLayout operationLayout = new HorizontalLayout();
				
				if (elementData.getSafeVariety() == null) 
					return operationLayout;
				
				Label label = new Label();
				label.setContentMode(ContentMode.HTML);
				label.setWidth("20px");
				if (elementData.getSafeVariety().compareTo(new BigDecimal(0)) > 0)
					label.setValue("<span class=\"erp-txt-green\">↑</span>");
				else if (elementData.getSafeVariety().compareTo(new BigDecimal(0)) < 0)
					label.setValue("<span class=\"erp-txt-red\">↓</span>");
				else 
					label.setValue("<span class=\"erp-txt-orange\">→</span>");
				
				BigDecimalLabel dataLabel = new BigDecimalLabel(elementData.getSafeVariety(), 2, true);
				
				operationLayout.addComponents(label, dataLabel);
						
				return operationLayout;
			}
		});

		table.setVisibleColumns("id", "date", "buyingRate", "sellingRate", "middleRate", "variety", "safeMiddleRate", "safeVariety");

		List<RMBUSDResponse> rmbUSDList = rmbUSDSearchService.findRMBUSDBySql(null);
		updateRMBUSD(rmbUSDList);

		return table;
	}

	@Override
	public void enter(ViewChangeEvent event) {
		init();
	}

	@Override
	public String getPathName() {
		return "RMB-USD data list";
	}

	@Override
	public FontAwesome getPathIcon() {
		return FontAwesome.FILE_EXCEL_O;
	}

	@Override
	public String getViewName() {
		return RMB_USD_EXCEL_MANAGE_VIEW;
	}

	@Override
	public String getParentViewName() {
		return ExcelView.EXCEL_VIEW;
	}

}
