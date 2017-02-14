package com.bpt.ui.view.manage.item.item.query;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Component;

import com.bpt.entity.Item;
import com.bpt.entity.ItemGroup;
import com.bpt.ui.view.manage.item.item.ItemRefresh;
import com.bpt.ui.view.manage.item.item.create.CreateItemByGroupWindowImpl;
import com.bpt.ui.view.manage.item.item.edit.EditItemByGroupView;
import com.bpt.ui.view.manage.item.item.edit.EditItemByGroupViewImpl;
import com.bpt.ui.view.manage.team.team.edit.EditTeamView;
import com.bpt.ui.view.manage.team.team.edit.EditTeamViewImpl;
import com.constant.DisplayConstants;
import com.vaadin.data.util.BeanItemContainer;
import com.vaadin.event.FieldEvents.TextChangeEvent;
import com.vaadin.event.FieldEvents.TextChangeListener;
import com.vaadin.server.FontAwesome;
import com.vaadin.spring.annotation.UIScope;
import com.vaadin.ui.Alignment;
import com.vaadin.ui.Button;
import com.vaadin.ui.CssLayout;
import com.vaadin.ui.CustomComponent;
import com.vaadin.ui.GridLayout;
import com.vaadin.ui.HorizontalLayout;
import com.vaadin.ui.Label;
import com.vaadin.ui.Table;
import com.vaadin.ui.Table.ColumnGenerator;
import com.vaadin.ui.TextField;
import com.vaadin.ui.UI;
import com.vaadin.ui.VerticalLayout;
import com.vaadin.ui.themes.ValoTheme;

@SuppressWarnings("serial")
@Component
@UIScope
public class QueryItemByGroupSheetImpl extends CustomComponent implements QueryItemByGroupSheet, ItemRefresh {

	private QueryItemByGroupPresenter queryItemPresenter;
	private Table table;
	private BeanItemContainer<Item> container;
	private ApplicationContext context;
	private TextField searchText;
	private Button searchBtn;
	private Button add;
	
	public QueryItemByGroupSheetImpl(@Autowired ApplicationContext context) {
		this.context = context;
		this.queryItemPresenter = context.getBean(QueryItemByGroupPresenter.class, this);
		init();
	}

	private void init() {
		setCaption(DisplayConstants.item);
		// 主布局
		VerticalLayout mainlayout = new VerticalLayout();
		mainlayout.setSizeFull();

		GridLayout operationLayout = new GridLayout(2, 1);
		operationLayout.setWidth("100%");
		operationLayout.setHeight("80px");
		mainlayout.addComponent(operationLayout);

		// 搜索框
		searchText = new TextField();
		searchText.setInputPrompt("name/description");
		searchText.setWidth("100%");
		searchText.addStyleName("crm-form-control");
		// 文本框回车查询
		searchText.addValueChangeListener(e -> search());
		
		searchBtn = new Button(FontAwesome.SEARCH);
		searchBtn.addStyleName("crm-input-addon");
		// 搜索按钮
		searchBtn.addClickListener(e -> {
			search();
		});
		CssLayout grouplayout = new CssLayout(searchText, searchBtn);
		grouplayout.setWidth("500px");
		grouplayout.setStyleName(ValoTheme.LAYOUT_COMPONENT_GROUP);
		grouplayout.addStyleName("crm-input-group");
		operationLayout.addComponent(grouplayout, 0, 0);
		operationLayout.setComponentAlignment(grouplayout, Alignment.MIDDLE_LEFT);
		// 添加
		HorizontalLayout btnLayout = new HorizontalLayout();
		operationLayout.setWidth("100%");
		operationLayout.addComponent(btnLayout, 1, 0);
		operationLayout.setComponentAlignment(btnLayout, Alignment.MIDDLE_RIGHT);
		
		add = new Button("Add Item");
		add.setIcon(FontAwesome.PLUS);
		add.addStyleName("crm-btn crm-dark");
		btnLayout.addComponent(add);
		btnLayout.setComponentAlignment(add, Alignment.MIDDLE_RIGHT);

		Table table = buildTable();
		table.setWidth("100%");
		mainlayout.addComponent(table);
		mainlayout.setExpandRatio(table, 1.0f);
		
		setCompositionRoot(mainlayout);
		initEvent();
	}
	
	private Table buildTable() {

		table = new Table();
		table.addStyleName("crm-table crm-table-striped crm-table-hover");
		table.setPageLength(10);
		
		container = new BeanItemContainer<Item>(Item.class);
		table.setContainerDataSource(container);
		
        // 加入基础字段的列标题
		table.setColumnHeader("name", "name");
		table.setColumnHeader("group", "group");
		table.setColumnHeader("createBy", "create by");
		table.setColumnHeader("createTime", "create time");
		table.setColumnHeader("updateBy", "update by");
		table.setColumnHeader("updateTime", "update time");
		table.setColumnHeader("Action", "Action");
		
		table.addGeneratedColumn("group", new ColumnGenerator()
		{
		    @Override
		    public Object generateCell(final Table source, final Object itemId, Object columnId) {
		    	Item elementData = (Item) itemId;
		    	return new Label(elementData.getItemGroup().getGroupName());
		    }
		});
		
		table.addGeneratedColumn("createBy", new ColumnGenerator()
		{
		    @Override
		    public Object generateCell(final Table source, final Object itemId, Object columnId) {
		    	Item elementData = (Item) itemId;
		    	if (elementData.getCreateBy() == null)
		    		return new Label();
		    	else
		    		return new Label(elementData.getCreateBy().getUserid());
		    }
		});
		
		table.addGeneratedColumn("updateBy", new ColumnGenerator()
		{
		    @Override
		    public Object generateCell(final Table source, final Object itemId, Object columnId) {
		    	Item elementData = (Item) itemId;
		    	if (elementData.getUpdateBy() == null)
		    		return new Label();
		    	else
		    		return new Label(elementData.getUpdateBy().getUserid());
		    }
		});
		
		table.addGeneratedColumn("Action", new ColumnGenerator()
		{ // or instead of "Action" you can add ""
		    @Override
		    public Object generateCell(final Table source, final Object itemId, Object columnId) {
		    	Item elementData = (Item) itemId;
		    	
		    	HorizontalLayout operationLayout = new HorizontalLayout();
		    	
				Button editButton = new Button("Edit");
				editButton.setStyleName("link");
				editButton.addClickListener(e -> {
					UI.getCurrent().getNavigator().navigateTo(EditItemByGroupViewImpl.EDITITEMBYGROUP_VIEW);
					EditItemByGroupView editView = (EditItemByGroupView) UI.getCurrent().getNavigator()
							.getCurrentView();
					editView.init(elementData.getId());	
				});				
				
				operationLayout.addComponents(editButton);
				
				return operationLayout;
		    }
		});
		
		table.setVisibleColumns("name", "group", "createBy", "createTime", "updateBy", "updateTime", "Action");
		
		return table;
	}

	public void initEvent() {
		// 搜索按钮
		searchBtn.addClickListener(e -> {
			search();
		});
		// 添加
		add.addClickListener(e -> {
			CreateItemByGroupWindowImpl window = (CreateItemByGroupWindowImpl) context.getBean(CreateItemByGroupWindowImpl.class);
			UI.getCurrent().addWindow(window);
			
			window.initItem(queryItemPresenter.getItemGroup().getId());
		});

		// 搜索框的值改变事件
		searchText.addTextChangeListener( new TextChangeListener() {
			
			@Override
			public void textChange(TextChangeEvent event) {
				String str = event.getText();
				queryItemPresenter.queryByCondition(queryItemPresenter.getItemGroup(), str);;
			}
		});
	}
	
	@Override
	public void setItemList(List<Item> itemList) {
		container.removeAllItems();
		container.addAll(itemList);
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
		
		add.setCaption("Add " + itemGroup.getGroupName() + " Item");
		
		container.removeAllItems();
	}
}
