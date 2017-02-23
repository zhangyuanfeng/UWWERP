package com.bpt.ui.view.user.user.query;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.vaadin.addon.loadpanel.LoadHandler;
import org.vaadin.addon.loadpanel.LoadPanel;

import com.bpt.entity.User;
import com.bpt.ui.view.BaseView;
import com.bpt.ui.view.user.UserMemberView;
import com.bpt.ui.view.user.user.create.CreateUserWindowImpl;
import com.constant.DisplayConstants;
import com.constant.StringConstants;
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
import com.vaadin.ui.TextField;
import com.vaadin.ui.UI;
import com.vaadin.ui.VerticalLayout;
import com.vaadin.ui.themes.ValoTheme;

@SuppressWarnings("serial")
@UIScope
@SpringView(name = QueryUserViewImpl.USER_VIEW)
public class QueryUserViewImpl extends CustomComponent implements BaseView, QueryUserView {

	public final static String USER_VIEW = "userView";

	private GridLayout partyListLayout;

	private QueryUserPresenterImpl presenter;
	private ApplicationContext context;
	Button currentPage;
	private Button search;
	private Button plus;
	private TextField searchtext;

	private Pageable pageable;
	private Page<User> page;
	private LoadPanel panel;

	public QueryUserViewImpl(@Autowired ApplicationContext context) {
		this.context = context;
		presenter = context.getBean(QueryUserPresenterImpl.class, this);

		initUI();
		initEvent();
	}

	public void initUI(){
		// 主布局
		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.setSizeFull();
		mainLayout.setSpacing(true);

		VerticalLayout bodyLayout = buildInfo();
		bodyLayout.addStyleName("crm-box-block");
		mainLayout.addComponent(bodyLayout);
		mainLayout.setExpandRatio(bodyLayout, 15 * 1.0f);
				
		setSizeFull();
		setCompositionRoot(mainLayout);
	}

	public VerticalLayout buildInfo(){
		VerticalLayout bodyLayout=new VerticalLayout();
		bodyLayout.setSizeFull();
		
		// 查询布局
		VerticalLayout headerLayout = buildOptionLayout();
		bodyLayout.addComponent(headerLayout);

		//内容布局
		panel = buildLoadPanel();			
		bodyLayout.addComponent(panel);
		bodyLayout.setExpandRatio(panel, 1.0f);

		return bodyLayout;		
	}

	// 查询布局
	private VerticalLayout buildOptionLayout() {
		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.setWidth("100%");

		GridLayout headerLayout = new GridLayout(2, 1);
		headerLayout.setWidth("100%");
		headerLayout.setHeight("60px");
		mainLayout.addComponent(headerLayout);
		// 搜索框
		searchtext = new TextField();
		searchtext.setWidth("100%");
		searchtext.setInputPrompt("Please enter search criteria.");
		searchtext.addStyleName("crm-form-control");

		// 搜索按钮
		search = new Button(FontAwesome.SEARCH);
		search.addStyleName("crm-input-addon");
		// 查询布局
		CssLayout group = new CssLayout(searchtext,search);		
		group.setWidth("500px");
		group.addStyleName(ValoTheme.LAYOUT_COMPONENT_GROUP);
		//添加输入框组样式类
		group.addStyleName("crm-input-group");
		headerLayout.addComponent(group, 0, 0);
		headerLayout.setComponentAlignment(group, Alignment.MIDDLE_LEFT);

		// 添加按钮
		HorizontalLayout operationLayout = new HorizontalLayout();
		operationLayout.setWidth("100%");
		headerLayout.addComponent(operationLayout, 1, 0);
		headerLayout.setComponentAlignment(operationLayout, Alignment.MIDDLE_RIGHT);

		plus = new Button(StringConstants.ADD_USER);
		plus.setIcon(FontAwesome.PLUS);
		plus.addStyleName("crm-btn crm-dark");
		operationLayout.addComponent(plus);
		operationLayout.setComponentAlignment(plus, Alignment.MIDDLE_RIGHT);

		return mainLayout;
	}
	//内容布局
	public LoadPanel buildLoadPanel(){
		panel = new LoadPanel();
		panel.setStyleName("crm-scrollpanel");
		panel.setSizeFull();

		// 内容布局
		partyListLayout = new GridLayout(3, 1);
		partyListLayout.setWidth("100%");
		partyListLayout.setSpacing(false);
		partyListLayout.setPrimaryStyleName("crm-gridLayout");
		panel.setContent(partyListLayout);

		return panel;		
	}



	public void showPartyList(Page<User> list) {
		partyListLayout.removeAllComponents();	
		panel.init();
		
		page = list;
		for (User entity : list.getContent()) {
			showPartyInfo(entity);
		}
	}

	public void showPartyInfo(User entity) {
		UserCard pc = new UserCard(entity);
		partyListLayout.addComponent(pc);
	}

	/**
	 * 初始化事件
	 */
	private void initEvent() {
			// 搜索
		search.addClickListener(e -> {
			buttonSearch();
		});

		searchtext.addTextChangeListener(new TextChangeListener() {

			@Override
			public void textChange(TextChangeEvent event) {

				partyListLayout.removeAllComponents();	
				panel.init();

				pageable = new PageRequest(0, 12);
				String str = event.getText();
				presenter.search(str);

				panel.setLoadHandler(new LoadHandler() {

					@Override
					public void load() {
						String str = event.getText();
						presenter.search(str);
					}

					@Override
					public boolean hasMore() {
						if (page.hasNext()) {
							pageable = page.nextPageable();
							return true;
						}
						return false;
					}

				});

			}
		});

		// 添加
		plus.addClickListener(e -> {
			CreateUserWindowImpl newWindow = (CreateUserWindowImpl) context.getBean(CreateUserWindowImpl.class);
			UI.getCurrent().addWindow(newWindow);
		});
	}

	public void search() {
		presenter.search(searchtext.getValue());
	}

	@Override
	public void enter(ViewChangeEvent event) {

	}

	public QueryUserPresenterImpl getPresenter() {
		return presenter;
	}

	public void setPresenter(QueryUserPresenterImpl presenter) {
		this.presenter = presenter;
	}

	public void delete(Integer partyId) {
		presenter.delete(partyId);
	}

	public Pageable getPageable() {
		return pageable;
	}

	public void buttonSearch(){
		partyListLayout.removeAllComponents();	
		panel.init();

		pageable = new PageRequest(0, 12);

		presenter.search(searchtext.getValue());

		panel.setLoadHandler(new LoadHandler() {

			@Override
			public void load() {
				search();
			}

			@Override
			public boolean hasMore() {
				if (page.hasNext()) {
					pageable = page.nextPageable();
					return true;
				}
				return false;
			}

		});
	}

	@Override
	public String getPathName() {
		return "Users";
	}

	@Override
	public FontAwesome getPathIcon() {
		return FontAwesome.USERS;
	}

	@Override
	public String getViewName() {
		return USER_VIEW;
	}

	@Override
	public String getParentViewName() {
		return UserMemberView.USERMEMBER_VIEW;
	}
}
