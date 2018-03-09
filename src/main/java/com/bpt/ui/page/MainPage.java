package com.bpt.ui.page;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import com.bpt.ui.MainUI;
import com.bpt.ui.menu.MainMenu;
import com.bpt.ui.view.ViewNavigator;
import com.vaadin.navigator.ViewProvider;
import com.vaadin.ui.ComponentContainer;
import com.vaadin.ui.CssLayout;
import com.vaadin.ui.CustomComponent;
import com.vaadin.v7.ui.HorizontalLayout;
import com.vaadin.v7.ui.VerticalLayout;

/**
 * 主界面
 * 
 * @author 宋永
 *
 */
@SuppressWarnings("serial")
@Component
@Scope("prototype")
public class MainPage extends CustomComponent {

	public MainPage(@Autowired ApplicationContext cotext) {

		// 主界面采取左右布局，作为菜单，又为视图容器
		HorizontalLayout mainLayout = new HorizontalLayout();
		mainLayout.setSizeFull();
		mainLayout.addStyleName("mainview");

		// 添加主菜单
		mainLayout.addComponent(cotext.getBean(MainMenu.class));

		// 右侧布局
		VerticalLayout rgt = new VerticalLayout();
		rgt.addStyleName("crm-main-right");
		rgt.setSizeFull();
		mainLayout.addComponent(rgt);
		mainLayout.setExpandRatio(rgt, 1.0f);
		// 路径
		PathBar pathBar = new PathBar();
		pathBar.addStyleName("crm-navigation");
		rgt.addComponent(pathBar);
		// 添加内容容器
		ComponentContainer contentContainer = new CssLayout();
		contentContainer.addStyleName("view-content");
		// 添加样式类
		contentContainer.addStyleName("crm-view-container");
		contentContainer.setSizeFull();
		rgt.addComponent(contentContainer);
		rgt.setExpandRatio(contentContainer, 1.0f);

		// 以内容容器为核心创建导航器
		ViewProvider provider = MainUI.getProvider();
		new ViewNavigator(contentContainer, provider, pathBar);

		// CustomComponent默认继承HorizontalLayout，这里需要先全屏显示
		setSizeFull();
		setCompositionRoot(mainLayout);
	}

}
