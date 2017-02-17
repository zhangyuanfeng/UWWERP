package com.bpt.ui.view;

import com.vaadin.navigator.Navigator;
import com.vaadin.navigator.ViewProvider;
import com.vaadin.ui.ComponentContainer;
import com.vaadin.ui.UI;

@SuppressWarnings("serial")
public class ViewNavigator extends Navigator {
	

	public ViewNavigator(ComponentContainer container, ViewProvider provider) {
		//创建Navigator
		super(UI.getCurrent(), container);
		//添加视图提供者
		addProvider(provider);
		//设置错误的视图
		setErrorView(provider.getView("errorView"));
		//默认导航到主视图
		//navigateTo(ViewType.HOME.getViewName());
		navigateTo("approvalView");
	}
}
