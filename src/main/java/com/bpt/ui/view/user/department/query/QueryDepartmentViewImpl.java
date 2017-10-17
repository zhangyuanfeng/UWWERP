package com.bpt.ui.view.user.department.query;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;

import com.bpt.entity.CompanyDepartment;
import com.bpt.ui.view.BaseView;
import com.bpt.ui.view.user.UserMemberView;
import com.bpt.ui.view.user.department.create.CreateDepartmentWindow;
import com.bpt.ui.view.user.department.edit.EditDepartmentView;
import com.bpt.ui.view.user.department.edit.EditDepartmentViewImpl;
import com.constant.StringConstants;
import com.vaadin.v7.data.util.BeanItemContainer;
import com.vaadin.v7.event.FieldEvents.TextChangeEvent;
import com.vaadin.v7.event.FieldEvents.TextChangeListener;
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
import com.vaadin.v7.ui.Label;
import com.vaadin.v7.ui.Table;
import com.vaadin.v7.ui.Table.ColumnGenerator;
import com.vaadin.v7.ui.TextField;
import com.vaadin.ui.UI;
import com.vaadin.v7.ui.VerticalLayout;
import com.vaadin.ui.Window;
import com.vaadin.ui.themes.ValoTheme;

@SuppressWarnings("serial")
@UIScope
@SpringView(name = QueryDepartmentViewImpl.DEPARTMENT_VIEW)
public class QueryDepartmentViewImpl extends CustomComponent implements BaseView, QueryDepartmentView {

	public final static String DEPARTMENT_VIEW = "departmentView";
	
	private QueryDepartmentPresenterImpl presenter;

	private Table table;
	private BeanItemContainer<CompanyDepartment> container;
	private ApplicationContext context;
	private TextField searchText;
	private Button searchBtn;
	private Button add;

	public QueryDepartmentViewImpl(@Autowired ApplicationContext context) {
		this.context = context;
		this.presenter = context.getBean(QueryDepartmentPresenterImpl.class, this);
		init();
	}

	private void init() {
		setSizeFull();
		// 主布局
		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.addStyleName("erp-box-block");
		mainLayout.setSizeFull();
		setCompositionRoot(mainLayout);
		
		/*
		GridLayout operationLayout = new GridLayout(2, 1);
		operationLayout.setWidth("100%");
		operationLayout.setHeight("80px");
		mainlayout.addComponent(operationLayout);
		 */
		
		// 查询布局
		CssLayout headerLayout = buildOptionLayout();
		mainLayout.addComponent(headerLayout);
		
		

		Table table = buildTable();
		table.setSizeFull();
		mainLayout.addComponent(table);
		mainLayout.setExpandRatio(table, 1.0f);
		
		setCompositionRoot(mainLayout);
		initEvent();
	}
	
	//操作栏
	private CssLayout buildOptionLayout(){
		//
		CssLayout headerLayout = new CssLayout();
		headerLayout.addStyleName("erp-pb-10 erp-clearfix");
		headerLayout.setWidth("100%");
		
		// 搜索框
		searchText = new TextField();
		searchText.setInputPrompt("code/name/company");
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
		add = new Button(StringConstants.ADD_DEPARTMENT);
		add.setIcon(FontAwesome.PLUS);
		add.addStyleName("erp-btn erp-primary erp-pull-right");
		headerLayout.addComponent(add);
		
		return headerLayout;
	}
	
	private Table buildTable() {

		table = new Table();
		table.setSizeFull();
		table.addStyleName("erp-table erp-table-striped");
		table.setPageLength(10);
		
		container = new BeanItemContainer<CompanyDepartment>(CompanyDepartment.class);
		table.setContainerDataSource(container);
		
        // 加入基础字段的列标题
		table.setColumnHeader("departmentCode", StringConstants.DEPARTMENT_CODE);
		table.setColumnHeader("name", StringConstants.COMMODITY_NAME);
		table.setColumnHeader("company", StringConstants.DEPARTMENT_COMPANY);
		table.setColumnHeader("Action", StringConstants.ACTION);
		
		table.addGeneratedColumn("company", new ColumnGenerator()
		{
		    @Override
		    public Object generateCell(final Table source, final Object itemId, Object columnId) {
		    	CompanyDepartment elementData = (CompanyDepartment) itemId;
		    	return new Label(elementData.getCompany().getCompanyName());
		    }
		});
		
		table.addGeneratedColumn("Action", new ColumnGenerator()
		{ // or instead of "Action" you can add ""
		    @Override
		    public Object generateCell(final Table source, final Object itemId, Object columnId) {
		    	CompanyDepartment elementData = (CompanyDepartment) itemId;
		    	
		    	HorizontalLayout operationLayout = new HorizontalLayout();
		    	
				Button editButton = new Button(StringConstants.EDIT);
				editButton.setStyleName("link");
				editButton.addClickListener(e -> {
					UI.getCurrent().getNavigator().navigateTo(EditDepartmentViewImpl.EDITDEPARTMENT_VIEW);
					EditDepartmentView editView = (EditDepartmentView) UI.getCurrent().getNavigator()
							.getCurrentView();
					editView.init(elementData.getId());	
				});				
				
				operationLayout.addComponents(editButton);
				
				return operationLayout;
		    }
		});
		
		table.setVisibleColumns("departmentCode", "name", "company", "Action");
		
		return table;
	}

	public void initEvent() {
		// 搜索按钮
		searchBtn.addClickListener(e -> {
			search();
		});
		// 添加
		add.addClickListener(e -> {
			Window window = (Window) context.getBean(CreateDepartmentWindow.class);
			window.setWidth("400px");
			UI.getCurrent().addWindow(window);
		});

		// 搜索框的值改变事件
		searchText.addTextChangeListener( new TextChangeListener() {
			
			@Override
			public void textChange(TextChangeEvent event) {
				String str = event.getText();
				presenter.queryByCondition(str);
			}
		});
	}
	
	@Override
	public void setDepartmentList(List<CompanyDepartment> departmentList) {
		container.removeAllItems();
		container.addAll(departmentList);
	}

	@Override
	public void search() {
		presenter.queryByCondition(searchText.getValue());
	}

	@Override
	public void setPresenter(QueryDepartmentPresenterImpl presenter) {
		this.presenter = presenter;
	}

	@Override
	public QueryDepartmentPresenterImpl getPresenter() {
		return this.presenter;
	}

	@Override
	public void enter(ViewChangeEvent event) {
		
	}

	@Override
	public String getPathName() {
		return StringConstants.TEAM_DEPARTMENT;
	}

	@Override
	public FontAwesome getPathIcon() {
		return FontAwesome.USERS;
	}

	@Override
	public String getViewName() {
		return DEPARTMENT_VIEW;
	}

	@Override
	public String getParentViewName() {
		return UserMemberView.USERMEMBER_VIEW;
	}
}
