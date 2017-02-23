package com.bpt.ui.view.user;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;

import com.vaadin.navigator.View;
import com.vaadin.navigator.ViewChangeListener.ViewChangeEvent;
import com.vaadin.spring.annotation.SpringView;
import com.vaadin.spring.annotation.UIScope;
import com.vaadin.ui.Alignment;
import com.vaadin.ui.CssLayout;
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
public class UserMemberView extends CustomComponent implements View {

	public final static String USERMEMBER_VIEW = "userMemberView";

	public UserMemberView(@Autowired ApplicationContext context) {
		init();
	}

	private void init() {
		setSizeFull();

		// 主布局
		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.addStyleName("erp-box-block");
		mainLayout.setSizeFull();
		setCompositionRoot(mainLayout);

		//自定义布局
		CssLayout selectLayout = new CssLayout();
		
		selectLayout.addStyleName("erp-customCardView");
		mainLayout.addComponent(selectLayout);
		mainLayout.setComponentAlignment(selectLayout, Alignment.MIDDLE_CENTER);
		
		// 添加模块
		UserMemberCard card = null;
		if(UserMemberType.values().length > 6){
			selectLayout.setSizeFull();
		}
		
		for (UserMemberType manageType : UserMemberType.values()) {
			card = new UserMemberCard(manageType);
			selectLayout.addComponent(card);
		}

	}

	@Override
	public void enter(ViewChangeEvent event) {
		setSizeFull();
	}

}
