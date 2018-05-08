package com.bpt.ui.view.user.user.query;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import com.bpt.entity.User;
import com.bpt.ui.view.BaseView;
import com.bpt.ui.view.user.UserMemberView;
import com.bpt.ui.view.user.user.create.CreateUserWindowImpl;
import com.constant.StringConstants;
import com.google.gwt.event.dom.client.LoadHandler;
import com.vaadin.navigator.ViewChangeListener.ViewChangeEvent;
import com.vaadin.server.FontAwesome;
import com.vaadin.spring.annotation.SpringView;
import com.vaadin.spring.annotation.UIScope;
import com.vaadin.ui.Button;
import com.vaadin.ui.CssLayout;
import com.vaadin.ui.CustomComponent;
import com.vaadin.ui.Panel;
import com.vaadin.ui.UI;
import com.vaadin.ui.themes.ValoTheme;
import com.vaadin.v7.event.FieldEvents.TextChangeEvent;
import com.vaadin.v7.event.FieldEvents.TextChangeListener;
import com.vaadin.v7.ui.TextField;
import com.vaadin.v7.ui.VerticalLayout;

@SuppressWarnings("serial")
@UIScope
@SpringView(name = QueryUserViewImpl.USER_VIEW)
public class QueryUserViewImpl extends CustomComponent implements BaseView, QueryUserView {

	public final static String USER_VIEW = "userView";

	// private GridLayout partyListLayout;

	private QueryUserPresenterImpl presenter;
	private ApplicationContext context;
	Button currentPage;
	private Button search;
	private Button plus;
	private TextField searchtext;

	private Pageable pageable;
	private Page<User> page;
	private Panel panel;
	private CssLayout panellyt;

	public QueryUserViewImpl(@Autowired ApplicationContext context) {
		this.context = context;
		presenter = context.getBean(QueryUserPresenterImpl.class, this);

		initUI();
		initEvent();
	}

	public void initUI() {
		// 主布局
		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.addStyleName("erp-box-block");
		mainLayout.setSizeFull();
		setCompositionRoot(mainLayout);

		// 展示
		// 查询布局
		CssLayout headerLayout = buildOptionLayout();
		mainLayout.addComponent(headerLayout);

		// 内容布局
		panel = buildLoadPanel();
		panel.setWidth("100%");
		mainLayout.addComponent(panel);
		mainLayout.setExpandRatio(panel, 1.0f);

		setSizeFull();
		setCompositionRoot(mainLayout);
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
		CssLayout group = new CssLayout(searchtext, search);
		group.setWidth("500px");
		group.addStyleName(ValoTheme.LAYOUT_COMPONENT_GROUP);
		// 添加输入框组样式类
		group.addStyleName("erp-input-group");
		headerLayout.addComponent(group);

		// 添加按钮
		plus = new Button(StringConstants.ADD_USER);
		plus.setIcon(FontAwesome.PLUS);
		plus.addStyleName("erp-btn erp-primary erp-pull-right");
		headerLayout.addComponent(plus);

		return headerLayout;
	}

	// 内容布局
	public Panel buildLoadPanel() {
		// 自定义布局
		panel = new Panel();
		panel.setSizeFull();

		panellyt = new CssLayout();
		panellyt.addStyleName("erp-customCardView erp-scrollabled-y");
		panel.setContent(panellyt);

		return panel;
	}

	public void showUserList(Page<User> list) {
		//panellyt.removeAllComponents();

		page = list;
		for (User entity : list.getContent()) {
			showPartyInfo(entity);
		}
	}

	public void showPartyInfo(User entity) {
		UserCard pc = context.getBean(UserCard.class, entity);
		panellyt.addComponent(pc);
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

				panellyt.removeAllComponents();

				pageable = new PageRequest(0, Integer.MAX_VALUE);
				String str = event.getText();
				presenter.search(str);

//				panel.setLoadHandler(new LoadHandler() {
//
//					@Override
//					public void load() {
//						String str = event.getText();
//						presenter.search(str);
//					}
//
//					@Override
//					public boolean hasMore() {
//						if (page.hasNext()) {
//							pageable = page.nextPageable();
//							return true;
//						}
//						return false;
//					}
//
//				});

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

	public void buttonSearch() {
		panellyt.removeAllComponents();

		pageable = new PageRequest(0, Integer.MAX_VALUE);

		presenter.search(searchtext.getValue());

//		panel.setLoadHandler(new LoadHandler() {
//
//			@Override
//			public void load() {
//				search();
//			}
//
//			@Override
//			public boolean hasMore() {
//				if (page.hasNext()) {
//					pageable = page.nextPageable();
//					return true;
//				}
//				return false;
//			}
//
//		});

	}

	@Override
	public String getPathName() {
		return StringConstants.Users;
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
