package com.bpt.ui.view.user.company.query;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import com.bpt.entity.UserCompany;
import com.bpt.ui.component.MessageBox;
import com.bpt.ui.view.BaseView;
import com.bpt.ui.view.user.UserMemberView;
import com.bpt.ui.view.user.company.create.CreateUserCompanyWindowImpl;
import com.constant.StringConstants;
import com.vaadin.data.util.BeanItemContainer;
import com.vaadin.event.FieldEvents.TextChangeEvent;
import com.vaadin.event.FieldEvents.TextChangeListener;
import com.vaadin.navigator.ViewChangeListener.ViewChangeEvent;
import com.vaadin.server.FontAwesome;
import com.vaadin.spring.annotation.SpringView;
import com.vaadin.spring.annotation.UIScope;
import com.vaadin.ui.Button;
import com.vaadin.ui.CssLayout;
import com.vaadin.ui.CustomComponent;
import com.vaadin.ui.HorizontalLayout;
import com.vaadin.ui.Label;
import com.vaadin.ui.Table;
import com.vaadin.ui.Table.ColumnGenerator;
import com.vaadin.ui.TextField;
import com.vaadin.ui.UI;
import com.vaadin.ui.VerticalLayout;
import com.vaadin.ui.themes.ValoTheme;

@SuppressWarnings("serial")
@UIScope
@SpringView(name = QueryUserCompanyViewImpl.USERCOMPANY_VIEW)
public class QueryUserCompanyViewImpl extends CustomComponent implements BaseView, QueryUserCompanyView {

	public final static String USERCOMPANY_VIEW = "userCompanyView";

	private QueryUserCompanyViewPresenterImpl presenter;
	private ApplicationContext context;
	private Button search;
	private Button plus;
	private TextField searchtext;

	private Table table;
	private BeanItemContainer<UserCompany> container;

	public QueryUserCompanyViewImpl(@Autowired ApplicationContext context) {
		this.context = context;
		presenter = context.getBean(QueryUserCompanyViewPresenterImpl.class, this);

		initUI();
		initEvent();
	}

	public void initUI(){
		
		// 主布局
		// 内容展示
		VerticalLayout bodyLayout = buildInfo();
		bodyLayout.addStyleName("erp-box-block");
		
		setCompositionRoot(bodyLayout);
		setSizeFull();
	}

	public VerticalLayout buildInfo(){
		VerticalLayout bodyLayout=new VerticalLayout();
		bodyLayout.setSizeFull();
		
		// 查询布局
		CssLayout headerLayout = buildOptionLayout();
		bodyLayout.addComponent(headerLayout);

		Table table = buildTable();
		table.setSizeFull();
		bodyLayout.addComponent(table);
		bodyLayout.setExpandRatio(table, 1.0f);
		
		return bodyLayout;		
	}

	// 查询布局
	private CssLayout buildOptionLayout() {
		CssLayout headerLayout = new CssLayout();
		headerLayout.addStyleName("erp-pb-10 erp-clearfix");
		headerLayout.setWidth("100%");
		
		// 搜索框
		searchtext = new TextField();
		searchtext.setWidth("100%");
		searchtext.setInputPrompt("Please enter search criteria.");
		searchtext.addStyleName("erp-form-control");

		// 搜索按钮
		search = new Button(FontAwesome.SEARCH);
		search.addStyleName("erp-input-addon");
		
		// 查询布局
		CssLayout group = new CssLayout(searchtext,search);		
		group.setWidth("500px");
		group.addStyleName(ValoTheme.LAYOUT_COMPONENT_GROUP);
		//添加输入框组样式类
		group.addStyleName("erp-input-group erp-pull-left");
		headerLayout.addComponent(group);
		//headerLayout.setComponentAlignment(group, Alignment.MIDDLE_LEFT);

		// 添加按钮
		plus = new Button(StringConstants.ADD_COMPANY);
		plus.setIcon(FontAwesome.PLUS);
		plus.addStyleName("erp-btn erp-primary erp-pull-right");
		headerLayout.addComponent(plus);
		//operationLayout.setComponentAlignment(plus, Alignment.MIDDLE_RIGHT);


		return headerLayout;
	}

	private Table buildTable() {

		table = new Table();
		table.setSizeFull();
		table.addStyleName("erp-table erp-table-striped");;
		table.setPageLength(10);
		
		container = new BeanItemContainer<UserCompany>(UserCompany.class);
		table.setContainerDataSource(container);
		
        // 加入基础字段的列标题
		table.setColumnHeader("companyName", StringConstants.COMPANY_NAME);
		table.setColumnHeader("companyCode", StringConstants.COMPANY_CODE);
		table.setColumnHeader("companyType", StringConstants.COMPANY_TYPE);
		table.setColumnHeader("companyNameCn", StringConstants.COMPANY_NAME_CN);
		table.setColumnHeader("companyAddress", StringConstants.COMPANY_ADDRESS);
		table.setColumnHeader("companyPhone", StringConstants.COMPANY_PHONE);
		table.setColumnHeader("companyFax", StringConstants.COMPANY_FAX);
		table.setColumnHeader("companyEmail", StringConstants.COMPANY_EMAIL);
		table.setColumnHeader("Action", StringConstants.ACTION);
		
		table.addGeneratedColumn("companyName", new ColumnGenerator()
		{
		    @Override
		    public Object generateCell(final Table source, final Object itemId, Object columnId) {
		    	UserCompany elementData = (UserCompany) itemId;
		    	return new Label(elementData.getCompany().getCompanyName());
		    }
		});
		
		table.addGeneratedColumn("companyType", new ColumnGenerator()
		{
		    @Override
		    public Object generateCell(final Table source, final Object itemId, Object columnId) {
		    	UserCompany elementData = (UserCompany) itemId;
		    	return new Label(elementData.getCompany().getCompanyType().getName());
		    }
		});
		
		table.addGeneratedColumn("companyNameCn", new ColumnGenerator()
		{
		    @Override
		    public Object generateCell(final Table source, final Object itemId, Object columnId) {
		    	UserCompany elementData = (UserCompany) itemId;
		    	return new Label(elementData.getCompany().getCompanyNameCn());
		    }
		});
		
		table.addGeneratedColumn("companyAddress", new ColumnGenerator()
		{
		    @Override
		    public Object generateCell(final Table source, final Object itemId, Object columnId) {
		    	UserCompany elementData = (UserCompany) itemId;
		    	return new Label(elementData.getCompany().getCompanyAddress());
		    }
		});
		
		table.addGeneratedColumn("companyPhone", new ColumnGenerator()
		{
		    @Override
		    public Object generateCell(final Table source, final Object itemId, Object columnId) {
		    	UserCompany elementData = (UserCompany) itemId;
		    	return new Label(elementData.getCompany().getCompanyPhone());
		    }
		});
		
		table.addGeneratedColumn("companyFax", new ColumnGenerator()
		{
		    @Override
		    public Object generateCell(final Table source, final Object itemId, Object columnId) {
		    	UserCompany elementData = (UserCompany) itemId;
		    	return new Label(elementData.getCompany().getCompanyFax());
		    }
		});
		
		table.addGeneratedColumn("companyEmail", new ColumnGenerator()
		{
		    @Override
		    public Object generateCell(final Table source, final Object itemId, Object columnId) {
		    	UserCompany elementData = (UserCompany) itemId;
		    	return new Label(elementData.getCompany().getCompanyEmail());
		    }
		});
		
		table.addGeneratedColumn("Action", new ColumnGenerator()
		{ // or instead of "Action" you can add ""
		    @Override
		    public Object generateCell(final Table source, final Object itemId, Object columnId) {
		    	UserCompany elementData = (UserCompany) itemId;
		    	
		    	HorizontalLayout operationLayout = new HorizontalLayout();
		    	
				Button deleteButton = new Button(StringConstants.DELETE);
				deleteButton.setStyleName("link");
				deleteButton.addClickListener(e -> {
					UI.getCurrent().addWindow(buildDeleteCompanyMessageBox(elementData));
				});				
				
				operationLayout.addComponents(deleteButton);
				
				return operationLayout;
		    }
		});
		
		table.setVisibleColumns("companyName", "companyCode", "companyType", "companyNameCn", 
				"companyAddress", "companyPhone", "companyFax", "companyEmail", "Action");
		
		return table;
	}
	public MessageBox buildDeleteCompanyMessageBox(UserCompany elementData){
		// Company删除提示框
		MessageBox box = new MessageBox();
		box.setBtnDeleteIcon();
		box.setInfo("Are you sure you want to delete？");
		box.setYesBtnEvent(e ->{
			box.close();
			// 删除
			deleteCompany(elementData);
		});
		box.setNoBtnEvent(e->{box.close();});
		return box;
	}
	// 删除公司
	public void deleteCompany(UserCompany elementData){
		presenter.delete(elementData);
		search();
	}
	public void showCompanyList(List<UserCompany> list) {
		container.removeAllItems();
		container.addAll(list);
	}

	/**
	 * 初始化事件
	 */
	private void initEvent() {
			// 搜索
		search.addClickListener(e -> {
			search();
		});

		searchtext.addTextChangeListener(new TextChangeListener() {

			@Override
			public void textChange(TextChangeEvent event) {
				String str = event.getText();
				presenter.search(str);;
			}
		});

		// 添加
		plus.addClickListener(e -> {
			CreateUserCompanyWindowImpl window = (CreateUserCompanyWindowImpl) context.getBean(CreateUserCompanyWindowImpl.class);
			UI.getCurrent().addWindow(window);
		});
	}

	public void search() {
		presenter.search(searchtext.getValue());
	}

	@Override
	public void enter(ViewChangeEvent event) {

	}

	public QueryUserCompanyViewPresenterImpl getPresenter() {
		return presenter;
	}

	public void setPresenter(QueryUserCompanyViewPresenterImpl presenter) {
		this.presenter = presenter;
	}

	@Override
	public String getPathName() {
		return StringConstants.DEPARTMENT_COMPANY;
	}

	@Override
	public FontAwesome getPathIcon() {
		return FontAwesome.USERS;
	}

	@Override
	public String getViewName() {
		return USERCOMPANY_VIEW;
	}

	@Override
	public String getParentViewName() {
		return UserMemberView.USERMEMBER_VIEW;
	}
}
