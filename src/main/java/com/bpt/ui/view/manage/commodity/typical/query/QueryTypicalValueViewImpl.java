package com.bpt.ui.view.manage.commodity.typical.query;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import com.bpt.entity.CommodityTypicalValue;
import com.bpt.ui.view.manage.commodity.CommodityManageRefresh;
import com.bpt.ui.view.manage.commodity.typical.create.CreateTypicalValueWindow;
import com.constant.DisplayConstants;
import com.constant.StringConstants;
import com.vaadin.server.FontAwesome;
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

@Component
@Scope("prototype")
@SuppressWarnings({"serial"})
public class QueryTypicalValueViewImpl extends CustomComponent implements QueryTypicalValueView, CommodityManageRefresh {

	private QueryTypicalValuePresenter presenter;
	private GridLayout grid;
	private ApplicationContext context;

	// 新增按钮
	private Button createButton;
	private Button searchButton;

	private TextField searchText;

	public QueryTypicalValueViewImpl(@Autowired ApplicationContext context) {
		this.context = context;
		this.presenter = context.getBean(QueryTypicalValuePresenter.class, this);
		initUI();
	}

	private void initUI() {
		setSizeFull();
		setCaption(DisplayConstants.typicalValue);
		
		// 主布局
		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.addStyleName("erp-box-block");
		mainLayout.setSizeFull();

		// 查询布局
		CssLayout headerLayout = buildOptionLayout();
		mainLayout.addComponent(headerLayout);
		
	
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
		
		mainLayout.addComponent(panel);
		mainLayout.setExpandRatio(panel, 1.0f);
		
		setCompositionRoot(mainLayout);

		initEvent();

	}
	
	private CssLayout buildOptionLayout(){
		CssLayout headerLayout = new CssLayout();
		headerLayout.addStyleName("erp-pb-10 erp-clearfix");
		headerLayout.setWidth("100%");
		
		// 搜索框
		searchText = new TextField();
		searchText.setInputPrompt("commodity/parameter/value");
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
		createButton = new Button(StringConstants.ADD_TYPICALVALUE);
		createButton.setIcon(FontAwesome.PLUS);
		createButton.addStyleName("erp-btn erp-primary erp-pull-right");
		headerLayout.addComponent(createButton);

		return headerLayout;
	}

	private void initEvent() {
		createButton.addClickListener(e -> {
			Window window = (Window) context.getBean(CreateTypicalValueWindow.class);
			UI.getCurrent().addWindow(window);

		});

		searchButton.addClickListener(e -> {
			presenter.queryByCondition(searchText.getValue());
		});
	}

	@Override
	public void setTypicalValueList(List<CommodityTypicalValue> typicalValueList) {
		grid.removeAllComponents();
		TypicalValueCard card = null;
		for (CommodityTypicalValue typicalValue : typicalValueList) {
			card = new TypicalValueCard(typicalValue);
			grid.addComponent(card);
			grid.setComponentAlignment(card, Alignment.MIDDLE_CENTER);
		}
	}

	@Override
	public void refresh() {
		presenter.queryByCondition(searchText.getValue());
	}

}
