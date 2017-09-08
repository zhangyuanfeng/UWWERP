package com.bpt.ui.view;

import com.vaadin.navigator.View;
import com.vaadin.navigator.ViewChangeListener.ViewChangeEvent;
import com.vaadin.server.FontAwesome;

public interface BaseView extends View {

	// 获取当前视图在导航路径中显示的名称
	public String getPathName();
	
	// 获取当前视图在导航路径中显示的图标
	public FontAwesome getPathIcon();

	// 获取当前视图的名称
	public String getViewName();

	// 获取当前视图的父级视图的名称
	public String getParentViewName();
	
}
