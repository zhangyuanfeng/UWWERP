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
import com.constant.DisplayConstants;
import com.constant.StringConstants;
import com.vaadin.v7.data.util.BeanItemContainer;
import com.vaadin.v7.event.FieldEvents.TextChangeEvent;
import com.vaadin.v7.event.FieldEvents.TextChangeListener;
import com.vaadin.server.FontAwesome;
import com.vaadin.spring.annotation.UIScope;
import com.vaadin.ui.Alignment;
import com.vaadin.ui.Button;
import com.vaadin.ui.CssLayout;
import com.vaadin.ui.CustomComponent;
import com.vaadin.ui.GridLayout;
import com.vaadin.v7.ui.HorizontalLayout;
import com.vaadin.v7.ui.Label;
import com.vaadin.v7.ui.Table;
import com.vaadin.v7.ui.Table.ColumnGenerator;
import com.vaadin.v7.ui.TextField;
import com.vaadin.ui.UI;
import com.vaadin.v7.ui.VerticalLayout;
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
		setSizeFull();
		
		// 主布局
		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.addStyleName("erp-box-block");
		mainLayout.setSizeFull();
		setCompositionRoot(mainLayout);
		
		// 查询布局
		CssLayout operationLayout = buildOptionLayout();
		mainLayout.addComponent(operationLayout);

		//表格
		Table table = buildTable();
		table.setSizeFull();
		mainLayout.addComponent(table);
		mainLayout.setExpandRatio(table, 1.0f);
		
		setCompositionRoot(mainLayout);
		initEvent();
	}
	
	private CssLayout buildOptionLayout(){
		CssLayout headerLayout = new CssLayout();
		headerLayout.addStyleName("erp-pb-10 erp-clearfix");
		headerLayout.setWidth("100%");
		
		// 搜索框
		searchText = new TextField();
		searchText.setInputPrompt("name/description");
		searchText.setWidth("100%");
		searchText.addStyleName("erp-form-control");
		// 文本框回车查询
		searchText.addValueChangeListener(e -> search());
				
		searchBtn = new Button(FontAwesome.SEARCH);
		searchBtn.addStyleName("erp-input-addon");
		// 搜索按钮
		searchBtn.addClickListener(e -> {
			search();
		});
		CssLayout grouplayout = new CssLayout(searchText, searchBtn);
		grouplayout.setWidth("500px");
		grouplayout.addStyleName("erp-input-group");
		headerLayout.addComponent(grouplayout);
		
		// 添加
		add = new Button(StringConstants.Add_Item);
		add.setIcon(FontAwesome.PLUS);
		add.addStyleName("erp-btn erp-primary erp-pull-right");
		headerLayout.addComponent(add);
		
		return headerLayout;
	}
	
	private Table buildTable() {

		table = new Table();
		table.addStyleName("erp-table erp-table-striped");
		//table.setPageLength(10);
		
		container = new BeanItemContainer<Item>(Item.class);
		table.setContainerDataSource(container);
		
        // 加入基础字段的列标题
		table.setColumnHeader("name", StringConstants.COMPANY_NAME);
		table.setColumnHeader("group", StringConstants.Group);
		table.setColumnHeader("createBy", StringConstants.Creat_By);
		table.setColumnHeader("createTime", StringConstants.Create_Time);
		table.setColumnHeader("updateBy", StringConstants.update_by);
		table.setColumnHeader("updateTime", StringConstants.update_time);
		table.setColumnHeader("Action", StringConstants.ACTION);
		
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
		    	
				Button editButton = new Button(StringConstants.EDIT);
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
