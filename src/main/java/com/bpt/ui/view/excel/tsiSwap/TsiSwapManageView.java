package com.bpt.ui.view.excel.tsiSwap;

import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.List;

import javax.annotation.PostConstruct;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;

import com.bpt.entity.MarketElement;
import com.bpt.entity.TSISwap;
import com.bpt.service.TSISwapService;
import com.bpt.service.TsiSwapSearchService;
import com.bpt.ui.view.BaseView;
import com.bpt.ui.view.excel.ExcelView;
import com.bpt.ui.view.excel.market.MarketElementEditView;
import com.bpt.ui.view.excel.tsiSwap.search.TsiSwapRequest;
import com.bpt.ui.view.excel.tsiSwap.search.TsiSwapResponse;
import com.constant.StringConstants;
import com.vaadin.navigator.ViewChangeListener.ViewChangeEvent;
import com.vaadin.server.FontAwesome;
import com.vaadin.spring.annotation.SpringView;
import com.vaadin.spring.annotation.UIScope;
import com.vaadin.ui.Alignment;
import com.vaadin.ui.Button;
import com.vaadin.ui.CssLayout;
import com.vaadin.ui.CustomComponent;
import com.vaadin.ui.UI;
import com.vaadin.v7.data.util.BeanItemContainer;
import com.vaadin.v7.shared.ui.datefield.Resolution;
import com.vaadin.v7.ui.DateField;
import com.vaadin.v7.ui.HorizontalLayout;
import com.vaadin.v7.ui.Label;
import com.vaadin.v7.ui.Table;
import com.vaadin.v7.ui.Table.ColumnGenerator;
import com.vaadin.v7.ui.VerticalLayout;

@SuppressWarnings("serial")
@UIScope
@SpringView(name = TsiSwapManageView.TSI_SWAP_EXCEL_MANAGE_VIEW)
public class TsiSwapManageView extends CustomComponent implements BaseView {

	public final static String TSI_SWAP_EXCEL_MANAGE_VIEW = "tsiSwapManageView";

	private BeanItemContainer<TsiSwapResponse> container;

	private Button searchBtn;
	private DateField startDateValue;
	private DateField endDateValue;
	private Label dateLabel;
	private Label toLabel;
	private Label averageValue;
	
	private Button addTsiSwap;
	
	@Autowired
	private TsiSwapSearchService tsiSwapSearchService;
	@Autowired
	private TSISwapService tsiSwapService;
	
	@Autowired
	private ApplicationContext context;
	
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
		CssLayout barlayout = buildBarlayout();
		mainLayout.addComponent(barlayout);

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
		
		//平均值
		HorizontalLayout arevageValueLayout = buildArevageValue();
		contentLayout.addComponent(arevageValueLayout);
		contentLayout.setComponentAlignment(arevageValueLayout, Alignment.MIDDLE_RIGHT);
		
		updateValue(tsiSwapSearchService.avgTsiSwapBySql(null));

		setSizeFull();
		setCompositionRoot(mainLayout);
	}
	
	private CssLayout buildBarlayout() {
		CssLayout barlayout = new CssLayout();
		barlayout.setWidth("100%");
		
		HorizontalLayout layout = new HorizontalLayout();
		barlayout.addComponent(layout);
		barlayout.setStyleName("erp-primary erp-pull-left");
		
		// 按照起止时间段搜索
		dateLabel = new Label("Date:");
		dateLabel.setStyleName("erp-form-label");
		layout.addComponent(dateLabel);
		startDateValue = new DateField();
		startDateValue.setResolution(Resolution.MONTH);
		startDateValue.addStyleName("erp-form-control");
		startDateValue.setWidth("120px");
		startDateValue.setDateFormat("yyyy-MM");
		layout.addComponent(startDateValue);
		
		toLabel = new Label("--");
		toLabel.setStyleName("erp-form-label");
		layout.addComponent(toLabel);

		endDateValue = new DateField();
		endDateValue.setResolution(Resolution.MONTH);
		endDateValue.addStyleName("erp-form-control");
		endDateValue.setWidth("120px");
		endDateValue.setDateFormat("yyyy-MM");
		layout.addComponent(endDateValue);
		
		//Search
		searchBtn = new Button("Search");
		searchBtn.setWidth("120px");
		searchBtn.addStyleName("erp-form-control");
		layout.addComponent(searchBtn);
		
		addTsiSwap = new Button("Add TSI Swap");
		addTsiSwap.setIcon(FontAwesome.PLUS);
		addTsiSwap.addStyleName("erp-btn erp-primary erp-pull-right");
		barlayout.addComponent(addTsiSwap);
		
		return barlayout;
	}
	
	private HorizontalLayout buildArevageValue(){
		HorizontalLayout mainLayout = new HorizontalLayout();
		Label caption = new Label("Average Value:");
		mainLayout.addComponent(caption);
		
		averageValue = new Label();
		averageValue.setWidth("100px");
		mainLayout.addComponent(averageValue);
		
		return mainLayout;
	}

	private void initEvent() {
		searchBtn.addClickListener(e -> {
			TsiSwapRequest request = new TsiSwapRequest();
			
			if(startDateValue.getValue() != null){
				request.setTsiSwapDateStart(startDateValue.getValue());
			}
			if(endDateValue.getValue() != null){
				request.setTsiSwapDateEnd(endDateValue.getValue());
			}
			
			//搜索结果列表
			List<TsiSwapResponse> tsiSwapList = tsiSwapSearchService.findTsiSwapBySql(request);
			updateTsiSwap(tsiSwapList);
			//结果元素平均值
			updateValue(tsiSwapSearchService.avgTsiSwapBySql(request));
		});
		
		addTsiSwap.addClickListener(e -> {
			TsiSwapEditView editView = new TsiSwapEditView(context);
			editView.initData(new TSISwap());
			editView.setWidth("400px");
			UI.getCurrent().addWindow(editView);
		});
	}
	
	public void updateTsiSwap(List<TsiSwapResponse> tsiSwapList){
		container.removeAllItems();
		container.addAll(tsiSwapList);
	}
	
	private void updateValue(BigDecimal value){
		if(value == null)
			averageValue.setValue("");
		else {
			 BigDecimal decimal = value.setScale(2, BigDecimal.ROUND_HALF_UP);
			averageValue.setValue(decimal.toString());
		}
	}

	private Table buildTable() {

		Table table = new Table();

		container = new BeanItemContainer<TsiSwapResponse>(TsiSwapResponse.class);
		table.setContainerDataSource(container);
		// 表格样式
		table.addStyleName("erp-table erp-table-striped");

		table.setSelectable(true);

		table.setColumnHeader("tsiSwapId", "ID");
		table.setColumnHeader("tsiSwapDate", "Date");
		table.setColumnHeader("tsiSwapValue", "Value");
		table.setColumnHeader("action", "Action");

		SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
		table.addGeneratedColumn("tsiSwapDate", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				TsiSwapResponse elementData = (TsiSwapResponse) itemId;
				if (elementData.getTsiSwapDate() != null) {
					return new Label(sdf.format(elementData.getTsiSwapDate()));
				} else
					return new Label();
			}
		});

		table.addGeneratedColumn("tsiSwapValue", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				TsiSwapResponse elementData = (TsiSwapResponse) itemId;
				if (elementData.getTsiSwapValue() != null) {
					return new Label(elementData.getTsiSwapValue().toString());
				} else
					return new Label();
			}
		});
		
		table.addGeneratedColumn("action", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				TsiSwapResponse elementData = (TsiSwapResponse) itemId;
				
				HorizontalLayout operationLayout = new HorizontalLayout();
				
				Button editButton = new Button(StringConstants.EDIT);
				operationLayout.addComponents(editButton);
				
				editButton.setStyleName("link erp-txt-blue");
				
				editButton.addClickListener(e -> {
					
					TsiSwapEditView editView = new TsiSwapEditView(context);
					editView.initData(tsiSwapService.findById(elementData.getTsiSwapId()));
					editView.setWidth("400px");
					UI.getCurrent().addWindow(editView);
				});
				
				return operationLayout;
			}
		});

		table.setVisibleColumns("tsiSwapId", "tsiSwapDate", "tsiSwapValue", "action");

		container.removeAllItems();
		container.addAll(tsiSwapSearchService.findTsiSwapBySql(null));

		return table;
	}

	@Override
	public void enter(ViewChangeEvent event) {
		init();
	}

	@Override
	public String getPathName() {
		return "Market data list";
	}

	@Override
	public FontAwesome getPathIcon() {
		return FontAwesome.FILE_EXCEL_O;
	}

	@Override
	public String getViewName() {
		return TSI_SWAP_EXCEL_MANAGE_VIEW;
	}

	@Override
	public String getParentViewName() {
		return ExcelView.EXCEL_VIEW;
	}

}
