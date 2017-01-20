package com.bpt.ui.view.manage.item.itemByGroup.query;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Component;

import com.bpt.entity.Item;
import com.bpt.entity.ItemGroup;
import com.bpt.ui.view.manage.item.ItemRefresh;
import com.bpt.ui.view.manage.item.itemByGroup.create.CreateItemByGroupWindowImpl;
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
import com.vaadin.ui.themes.ValoTheme;

@SuppressWarnings("serial")
@Component
@UIScope
public class QueryItemByGroupSheetImpl extends CustomComponent implements QueryItemByGroupSheet, ItemRefresh {

	private QueryItemByGroupPresenter queryItemPresenter;
	private GridLayout grid;
	private ApplicationContext context;
	private TextField searchText;
	
	public QueryItemByGroupSheetImpl(@Autowired ApplicationContext context) {
		this.context = context;
		this.queryItemPresenter = context.getBean(QueryItemByGroupPresenter.class, this);
		init();
	}

	private void init() {
		setCaption(DisplayConstants.item);
		setSizeFull();
		// 主布局
		VerticalLayout mainlayout = new VerticalLayout();
		mainlayout.setSizeFull();
		setCompositionRoot(mainlayout);

		GridLayout operationLayout = new GridLayout(3, 1);
		operationLayout.setWidth("100%");
		operationLayout.setHeight("80px");
		mainlayout.addComponent(operationLayout);

		// 搜索框
		searchText = new TextField();
		searchText.setInputPrompt("group/name/description");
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
		operationLayout.addComponent(btnLayout, 2, 0);
		operationLayout.setComponentAlignment(btnLayout, Alignment.MIDDLE_RIGHT);
		Button add = new Button(FontAwesome.PLUS);
		add.addStyleName(ValoTheme.BUTTON_BORDERLESS);
		btnLayout.addComponent(add);
		add.addClickListener(e -> {
			CreateItemByGroupWindowImpl window = (CreateItemByGroupWindowImpl) context.getBean(CreateItemByGroupWindowImpl.class);
			UI.getCurrent().addWindow(window);
			
			window.initItemGroup(queryItemPresenter.getItemGroup().getId());
		});

		// 下方卡片布局
		Panel panel = new Panel();
		grid = new GridLayout(3, 1);
		grid.setMargin(true);
		grid.setSpacing(true);
		grid.setWidth("100%");
		panel.setSizeFull();
		panel.setContent(grid);

		mainlayout.addComponent(panel);
		mainlayout.setExpandRatio(panel, 1.0f);
	}

	@Override
	public void setItemList(List<Item> itemList) {
		grid.removeAllComponents();
		for (Item item : itemList) {
			ItemByGroupCard itemCard = new ItemByGroupCard(item);
			grid.addComponent(itemCard);
		}
	}

	@Override
	public void refresh() {
		search();
	}

	public void search() {
		queryItemPresenter.queryByCondition(queryItemPresenter.getItemGroup(), searchText.getValue());
	}
	
	public void initItemGroup(Integer itemGroupId) {
		queryItemPresenter.initItemGroup(itemGroupId);
		
		ItemGroup itemGroup = queryItemPresenter.getItemGroup();
		
		this.setCaption(itemGroup.getGroupName() + " " + DisplayConstants.item);
	}
}
