package com.bpt.ui.view.user.team.query;

import java.util.List;

import org.apache.activemq.shiro.authz.Action;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;

import com.bpt.entity.CompanyTeam;
import com.bpt.ui.view.BaseView;
import com.bpt.ui.view.user.UserMemberView;
import com.bpt.ui.view.user.team.create.CreateTeamWindow;
import com.bpt.ui.view.user.team.edit.EditTeamView;
import com.bpt.ui.view.user.team.edit.EditTeamViewImpl;
import com.constant.DisplayConstants;
import com.constant.StringConstants;
import com.vaadin.data.util.BeanItemContainer;
import com.vaadin.event.FieldEvents.TextChangeEvent;
import com.vaadin.event.FieldEvents.TextChangeListener;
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
import com.vaadin.ui.HorizontalLayout;
import com.vaadin.ui.Label;
import com.vaadin.ui.Table;
import com.vaadin.ui.Table.ColumnGenerator;
import com.vaadin.ui.TextField;
import com.vaadin.ui.UI;
import com.vaadin.ui.VerticalLayout;
import com.vaadin.ui.Window;
import com.vaadin.ui.themes.ValoTheme;

@SuppressWarnings("serial")
@UIScope
@SpringView(name = QueryTeamViewImpl.TEAM_VIEW)
public class QueryTeamViewImpl extends CustomComponent implements BaseView, QueryTeamView {

	public final static String TEAM_VIEW = "teamView";
	
	private QueryTeamPresenterImpl presenter;
	
	private Table table;
	private BeanItemContainer<CompanyTeam> container;
	private ApplicationContext context;
	private TextField searchText;
	private Button searchBtn;
	private Button add;

	public QueryTeamViewImpl(@Autowired ApplicationContext context) {
		this.context = context;
		this.presenter = context.getBean(QueryTeamPresenterImpl.class, this);
		init();
	}

	private void init() {
		setSizeFull();
		// 主布局
		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.addStyleName("erp-box-block");
		mainLayout.setSizeFull();
		setCompositionRoot(mainLayout);
		
		//展示
		// 查询布局
		CssLayout headerLayout = buildOptionLayout();
		mainLayout.addComponent(headerLayout);
				
		//GridLayout operationLayout = new GridLayout(2, 1);
		//operationLayout.setWidth("100%");
		//operationLayout.setHeight("80px");
		//mainlayout.addComponent(operationLayout);

		
		Table table = buildTable();
		table.setSizeFull();
		mainLayout.addComponent(table);
		mainLayout.setExpandRatio(table, 1.0f);
		
		setCompositionRoot(mainLayout);
		initEvent();
	}
	
	// 查询布局
	private CssLayout buildOptionLayout(){
		//
		CssLayout headerLayout = new CssLayout();
		headerLayout.addStyleName("erp-pb-10 erp-clearfix");
		headerLayout.setWidth("100%");
		
		// 搜索框
		searchText = new TextField();
		searchText.setInputPrompt("code/name/department/company");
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
		add = new Button(StringConstants.ADD_TEAM);
		add.setIcon(FontAwesome.PLUS);
		add.addStyleName("erp-btn erp-primary erp-pull-right");
		headerLayout.addComponent(add);

		return headerLayout;
	}
	
	private Table buildTable() {

		table = new Table();
		table.size();
		table.addStyleName("erp-table erp-table-striped");
		table.setPageLength(10);
		
		container = new BeanItemContainer<CompanyTeam>(CompanyTeam.class);
		table.setContainerDataSource(container);
		
        // 加入基础字段的列标题
		table.setColumnHeader("costCenterCode", StringConstants.Cost_Center);
		table.setColumnHeader("name", StringConstants.TEAM_NAME);
		table.setColumnHeader("department", StringConstants.TEAM_DEPARTMENT);
		table.setColumnHeader("company", StringConstants.DEPARTMENT_COMPANY);
		table.setColumnHeader("Action", StringConstants.ACTION);
		
		table.addGeneratedColumn("department", new ColumnGenerator()
		{
		    @Override
		    public Object generateCell(final Table source, final Object itemId, Object columnId) {
		    	CompanyTeam elementData = (CompanyTeam) itemId;
		    	return new Label(elementData.getDepartment().getName());
		    }
		});
		
		table.addGeneratedColumn("company", new ColumnGenerator()
		{
		    @Override
		    public Object generateCell(final Table source, final Object itemId, Object columnId) {
		    	CompanyTeam elementData = (CompanyTeam) itemId;
		    	return new Label(elementData.getDepartment().getCompany().getCompanyName());
		    }
		});
		
		table.addGeneratedColumn("Action", new ColumnGenerator()
		{ // or instead of "Action" you can add ""
		    @Override
		    public Object generateCell(final Table source, final Object itemId, Object columnId) {
		    	CompanyTeam elementData = (CompanyTeam) itemId;
		    	
		    	HorizontalLayout operationLayout = new HorizontalLayout();
		    	
				Button editButton = new Button(StringConstants.EDIT);
				editButton.setStyleName("link");
				editButton.addClickListener(e -> {
					UI.getCurrent().getNavigator().navigateTo(EditTeamViewImpl.EDITTEAM_VIEW);
					EditTeamView editView = (EditTeamView) UI.getCurrent().getNavigator()
							.getCurrentView();
					editView.init(elementData.getId());	
				});				
				
				operationLayout.addComponents(editButton);
				
				return operationLayout;
		    }
		});
		
		table.setVisibleColumns("costCenterCode", "name", "department", "company", "Action");
		
		return table;
	}

	public void initEvent() {
		// 搜索按钮
		searchBtn.addClickListener(e -> {
			search();
		});
		// 添加
		add.addClickListener(e -> {
			Window window = (Window) context.getBean(CreateTeamWindow.class);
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
	public void setTeamList(List<CompanyTeam> teamList) {
		container.removeAllItems();
		container.addAll(teamList);
	}

	public void search() {
		presenter.queryByCondition(searchText.getValue());
	}

	@Override
	public void setPresenter(QueryTeamPresenterImpl presenter) {
		this.presenter = presenter;
	}

	@Override
	public QueryTeamPresenterImpl getPresenter() {
		return this.presenter;
	}

	@Override
	public void enter(ViewChangeEvent event) {
		
	}

	@Override
	public String getPathName() {
		return "Team";
	}

	@Override
	public FontAwesome getPathIcon() {
		return FontAwesome.USERS;
	}

	@Override
	public String getViewName() {
		return TEAM_VIEW;
	}

	@Override
	public String getParentViewName() {
		return UserMemberView.USERMEMBER_VIEW;
	}
}
