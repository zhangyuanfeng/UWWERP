package com.bpt.ui.view.manage;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;

import com.bpt.ui.view.BaseView;
import com.bpt.ui.view.user.UserMemberType;
import com.constant.StringConstants;
import com.vaadin.navigator.View;
import com.vaadin.navigator.ViewChangeListener.ViewChangeEvent;
import com.vaadin.server.FontAwesome;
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
@SpringView(name = ManageView.MANAGE_VIEW)
public class ManageView extends CustomComponent implements BaseView {

	public final static String MANAGE_VIEW = "manageView";

	public ManageView(@Autowired ApplicationContext context) {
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
		ManageCard card = null;
		if(UserMemberType.values().length > 6){
			selectLayout.setSizeFull();
		}
		
		for (ManageType manageType : ManageType.values()) {
			card = new ManageCard(manageType);
			selectLayout.addComponent(card);
		}

	}

	@Override
	public void enter(ViewChangeEvent event) {
		setSizeFull();
	}

	@Override
	public String getPathName() {
		return StringConstants.Data_Manage;
	}

	@Override
	public FontAwesome getPathIcon() {
		return FontAwesome.DATABASE;
	}

	@Override
	public String getViewName() {
		return MANAGE_VIEW;
	}

	@Override
	public String getParentViewName() {
		return null;
	}

}
