package com.bpt.ui.view.manage.item.itemGroup.query;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Component;

import com.bpt.entity.ItemGroup;
import com.bpt.ui.view.manage.item.ItemGroupRefresh;
import com.bpt.ui.view.manage.item.itemGroup.create.CreateItemGroupWindow;
import com.constant.DisplayConstants;
import com.vaadin.server.FontAwesome;
import com.vaadin.spring.annotation.UIScope;
import com.vaadin.ui.Alignment;
import com.vaadin.ui.Button;
import com.vaadin.ui.CssLayout;
import com.vaadin.ui.CustomComponent;
import com.vaadin.ui.GridLayout;
import com.vaadin.ui.HorizontalLayout;
import com.vaadin.ui.Panel;
import com.vaadin.ui.TextField;
import com.vaadin.ui.UI;
import com.vaadin.ui.VerticalLayout;
import com.vaadin.ui.Window;
import com.vaadin.ui.themes.ValoTheme;

@SuppressWarnings("serial")
@Component
@UIScope
public class QueryItemGroupSheetImpl extends CustomComponent implements QueryItemGroupSheet, ItemGroupRefresh {

	private QueryItemGroupPresenter presenter;
	private GridLayout grid;
	private ApplicationContext context;
	private TextField searchText;

	public QueryItemGroupSheetImpl(@Autowired ApplicationContext context) {
		this.context = context;
		this.presenter = context.getBean(QueryItemGroupPresenter.class, this);
		init();
	}

	private void init() {
		setCaption(DisplayConstants.item_group);
		addStyleName("crm-tabs-item");

		// 主布局
		VerticalLayout mainlayout = new VerticalLayout();
		mainlayout.setSizeFull();

		GridLayout operationLayout = new GridLayout(3, 1);
		operationLayout.setWidth("100%");
		operationLayout.setHeight("80px");
		mainlayout.addComponent(operationLayout);
		// 搜索框
		searchText = new TextField();
		searchText.setInputPrompt("name/description");
		searchText.setWidth("500px");
		// 文本框回车查询
		searchText.addValueChangeListener(e -> search());

		Button searchBtn = new Button(FontAwesome.SEARCH);
		// 搜索按钮
		searchBtn.addClickListener(e -> {
			search();
		});

		CssLayout grouplayout = new CssLayout();
		grouplayout.addComponents(searchText, searchBtn);
		grouplayout.setStyleName(ValoTheme.LAYOUT_COMPONENT_GROUP);
		operationLayout.addComponent(grouplayout, 1, 0);
		operationLayout.setComponentAlignment(grouplayout, Alignment.MIDDLE_CENTER);

		// 添加
		HorizontalLayout btnLayout = new HorizontalLayout();
		operationLayout.setWidth("100%");
		operationLayout.addComponent(btnLayout, 2, 0);
		operationLayout.setComponentAlignment(btnLayout, Alignment.MIDDLE_RIGHT);

		Button add = new Button(FontAwesome.PLUS);
		add.addStyleName(ValoTheme.BUTTON_BORDERLESS);
		btnLayout.addComponent(add);
		add.addClickListener(e -> {
			Window window = (Window) context.getBean(CreateItemGroupWindow.class);
			UI.getCurrent().addWindow(window);
		});

		Panel panel = new Panel();
		grid = new GridLayout(3, 1);
		grid.setSpacing(true);
		grid.setMargin(true);
		grid.setWidth("100%");
		panel.setSizeFull();
		panel.setContent(grid);

		// 下方显示卡片布局
		mainlayout.addComponent(panel);
		mainlayout.setExpandRatio(panel, 1.0f);

		setSizeFull();
		setCompositionRoot(mainlayout);
	}

	@Override
	public void setItemGroupList(List<ItemGroup> itemGroupList) {
		grid.removeAllComponents();
		for (ItemGroup itemGroup : itemGroupList) {
			ItemGroupCard itemGroupCard = new ItemGroupCard(itemGroup);
			grid.addComponent(itemGroupCard);
		}

	}

	@Override
	public void refresh() {
		search();
	}

	public void search() {
		presenter.queryByCondition(searchText.getValue());
	}
}
