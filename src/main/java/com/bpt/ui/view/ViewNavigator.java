package com.bpt.ui.view;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import com.bpt.ui.page.PathBar;
import com.vaadin.navigator.Navigator;
import com.vaadin.navigator.ViewProvider;
import com.vaadin.ui.ComponentContainer;
import com.vaadin.ui.UI;

@SuppressWarnings("serial")
public class ViewNavigator extends Navigator {

	private ViewProvider provider;
	private PathBar pathBar;

	public ViewNavigator(ComponentContainer container, ViewProvider provider, PathBar pathBar) {
		// 创建Navigator
		super(UI.getCurrent(), container);
		// 添加视图提供者
		addProvider(provider);
		// 设置错误的视图
		setErrorView(provider.getView("errorView"));

		this.provider = provider;
		this.pathBar = pathBar;

		// 需要在添加视图改变监听器后，才可以设置默认导航到主视图
		navigateTo(ViewType.HOME.getViewName());

	}

	@Override
	public void navigateTo(String navigationState) {
		super.navigateTo(navigationState);

		// 当视图发生变化时，更新导航路径
		updatePathBar(navigationState);
	}

	private void updatePathBar(String viewName) {
		// 路径集合：顺序是从最高层路径到最底层路径
		List<BaseView> views = new ArrayList<>();

		// 视图
		BaseView view = null;
		do {
			view = (BaseView) provider.getView(viewName);
			views.add(view);
			// 取出父级视图名称
			viewName = view.getParentViewName();
		} while (viewName != null);
		// 集合反转
		Collections.reverse(views);
		// 更新路径
		pathBar.updatePath(views);
	}

}
