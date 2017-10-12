package com.bpt.ui.view.manage.commodity.commodity.query;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Component;

import com.bpt.entity.Commodity;
import com.bpt.ui.view.manage.commodity.CommodityManageRefresh;
import com.bpt.ui.view.manage.commodity.commodity.create.CreateCommodityWindow;
import com.constant.DisplayConstants;
import com.constant.StringConstants;
import com.vaadin.navigator.View;
import com.vaadin.navigator.ViewChangeListener.ViewChangeEvent;
import com.vaadin.server.FontAwesome;
import com.vaadin.spring.annotation.SpringView;
import com.vaadin.spring.annotation.UIScope;
import com.vaadin.ui.Alignment;
import com.vaadin.ui.Button;
import com.vaadin.ui.CssLayout;
import com.vaadin.ui.CustomComponent;
import com.vaadin.ui.GridLayout;
import com.vaadin.v7.ui.HorizontalLayout;
import com.vaadin.ui.Panel;
import com.vaadin.v7.ui.TextField;
import com.vaadin.ui.UI;
import com.vaadin.v7.ui.VerticalLayout;
import com.vaadin.ui.Window;
import com.vaadin.ui.themes.ValoTheme;

@SuppressWarnings({"serial"})
@Component
@UIScope
@SpringView(name = QueryCommodityViewImpl.COMMODITY_VIEW)
public class QueryCommodityViewImpl extends CustomComponent implements View, QueryCommodityView, CommodityManageRefresh {

	public final static String COMMODITY_VIEW = "commodityView";
	
	private QueryCommodityPresenter presenter;
	private GridLayout grid;
	private ApplicationContext context;

	// 新增按钮
	private Button createButton;
	private Button searchButton;

	private TextField searchText;

	public QueryCommodityViewImpl(@Autowired ApplicationContext context) {
		this.context = context;
		this.presenter = context.getBean(QueryCommodityPresenter.class, this);
		initUI();
	}

	private void initUI() {
		setSizeFull();
		setCaption(DisplayConstants.commodity);
		
		// 主布局
		VerticalLayout mainlayout = new VerticalLayout();
		mainlayout.addStyleName("erp-box-block");
		mainlayout.setSizeFull();

		// 查询布局
		CssLayout headerLayout = buildOptionLayout();
		mainlayout.addComponent(headerLayout);

		
		// 体布局
		Panel panel = new Panel();
		panel.setSizeFull();
		panel.addStyleName("erp-nobackground erp-noborder erp-p-0");
		
		// 网格布局
		grid = new GridLayout(3, 1);
		grid.setWidth("100%");
		grid.setSpacing(true);
		grid.setPrimaryStyleName("erp-gridLayout");
		panel.setContent(grid);
		
		mainlayout.addComponent(panel);
		mainlayout.setExpandRatio(panel, 1.0f);
		
		setCompositionRoot(mainlayout);

		initEvent();
	}
	
	private CssLayout buildOptionLayout(){
		CssLayout headerLayout = new CssLayout();
		headerLayout.addStyleName("erp-pb-10 erp-clearfix");
		headerLayout.setWidth("100%");
		
		// 搜索框
		searchText = new TextField();
		searchText.setInputPrompt("class/name/origin/manufactory");
		searchText.setWidth("100%");
		searchText.addStyleName("erp-form-control");
		// 搜索按钮
		searchButton = new Button(FontAwesome.SEARCH);
		searchButton.addStyleName("erp-input-addon");
		// 组布局
		CssLayout group = new CssLayout(searchText, searchButton);
		group.setWidth("500px");
		group.addStyleName(ValoTheme.LAYOUT_COMPONENT_GROUP);
		//添加输入框组样式类
		group.addStyleName("erp-input-group");
		headerLayout.addComponent(group);

		// 新增
		createButton = new Button(StringConstants.ADD_COMMODITY);
		createButton.setIcon(FontAwesome.PLUS);
		createButton.addStyleName("erp-btn erp-primary erp-pull-right");
		headerLayout.addComponent(createButton);
		
		return headerLayout;
	}

	private void initEvent() {
		createButton.addClickListener(e -> {
			Window window = (Window) context.getBean(CreateCommodityWindow.class);
			UI.getCurrent().addWindow(window);
		});

		searchButton.addClickListener(e -> {
			presenter.queryByCondition(searchText.getValue());
		});

	}

	@Override
	public void refresh() {
		presenter.queryByCondition(searchText.getValue());
	}

	@Override
	public void setCommodityList(List<Commodity> commodityList) {
		grid.removeAllComponents();
		CommodityCard card = null;
		for (Commodity commodity : commodityList) {
			card = new CommodityCard(commodity);
			grid.addComponent(card);
			grid.setComponentAlignment(card, Alignment.MIDDLE_CENTER);
		}

	}

	@Override
	public void enter(ViewChangeEvent event) {
		// TODO Auto-generated method stub
	}
}
