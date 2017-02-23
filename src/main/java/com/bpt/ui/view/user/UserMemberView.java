package com.bpt.ui.view.user;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;

import com.bpt.ui.view.BaseView;
import com.vaadin.navigator.View;
import com.vaadin.navigator.ViewChangeListener.ViewChangeEvent;
import com.vaadin.server.FontAwesome;
import com.vaadin.spring.annotation.SpringView;
import com.vaadin.spring.annotation.UIScope;
import com.vaadin.ui.Alignment;
import com.vaadin.ui.CustomComponent;
import com.vaadin.ui.GridLayout;
import com.vaadin.ui.Panel;
import com.vaadin.ui.VerticalLayout;

/**
 * 管理总界面
 * 
 * @author 宋永
 *
 */
@SuppressWarnings("serial")
@UIScope
@SpringView(name = UserMemberView.USERMEMBER_VIEW)
public class UserMemberView extends CustomComponent implements BaseView {

	public final static String USERMEMBER_VIEW = "userMemberView";

	public UserMemberView(@Autowired ApplicationContext context) {
		init();
	}

	private void init() {
		setSizeFull();

		// 主布局
		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.addStyleName("crm-box-block");
		mainLayout.setSizeFull();
		setCompositionRoot(mainLayout);

		Panel panel = new Panel();
		mainLayout.addComponent(panel);

		panel.setSizeFull();
		panel.addStyleName("crm-box-block crm-noborder crm-p-0");

		// 网格布局
		GridLayout selectLayout = new GridLayout(3, 1);
		panel.setContent(selectLayout);

		selectLayout.setWidth("100%");
		selectLayout.setSpacing(true);
		selectLayout.addStyleName("grid-layout-space-large");
		// mainLayout.addComponent(selectLayout);

		// 添加模块
		UserMemberCard card = null;
		for (UserMemberType manageType : UserMemberType.values()) {
			card = new UserMemberCard(manageType);
			// 添加模块样式类
			card.addStyleName("crm-card crm-card-block");
			selectLayout.addComponent(card);
			selectLayout.setComponentAlignment(card, Alignment.MIDDLE_CENTER);
		}

	}

	@Override
	public void enter(ViewChangeEvent event) {
		setSizeFull();
	}

	@Override
	public String getPathName() {
		return "User Manage";
	}

	@Override
	public FontAwesome getPathIcon() {
		return FontAwesome.USERS;
	}

	@Override
	public String getViewName() {
		return USERMEMBER_VIEW;
	}

	@Override
	public String getParentViewName() {
		return null;
	}

}
