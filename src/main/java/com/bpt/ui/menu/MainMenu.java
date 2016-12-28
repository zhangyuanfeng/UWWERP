package com.bpt.ui.menu;

import java.io.File;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Scope;

import com.bpt.entity.User;
import com.bpt.ui.MainUI;
import com.bpt.ui.event.LogoutEvent;
import com.bpt.ui.event.UpdateUserEvent;
import com.bpt.ui.menu.user.UpdateUserWindow;
import com.bpt.ui.view.ViewType;
import com.google.common.eventbus.Subscribe;
import com.vaadin.server.FileResource;
import com.vaadin.server.ThemeResource;
import com.vaadin.server.VaadinSession;
import com.vaadin.ui.Button;
import com.vaadin.ui.Component;
import com.vaadin.ui.CssLayout;
import com.vaadin.ui.CustomComponent;
import com.vaadin.ui.MenuBar;
import com.vaadin.ui.MenuBar.Command;
import com.vaadin.ui.MenuBar.MenuItem;
import com.vaadin.ui.UI;
import com.vaadin.ui.themes.ValoTheme;

/**
 * 菜单页，根据用户的选择来导航视图
 * 
 * @author 宋永
 *
 */
@SuppressWarnings("serial")
@org.springframework.stereotype.Component
@Scope("prototype")
public final class MainMenu extends CustomComponent {

	private MenuItem menuItem;

	private ApplicationContext context;

	public MainMenu(@Autowired ApplicationContext context) {
		this.context = context;
		// 设置菜单样式
		setPrimaryStyleName("valo-menu");
		setSizeUndefined();
		// 为菜单页添加内容
		setCompositionRoot(buildMenuContent());

		initUser();

		MainUI.getEventBus().register(this);
	}

	@Subscribe
	public void userUpdateEvent(final UpdateUserEvent event) {
		initUser();
	}

	/**
	 * 构建菜单的内容
	 * 
	 * @return
	 */
	private Component buildMenuContent() {

		final CssLayout menuContent = new CssLayout();
		menuContent.addStyleName("sidebar");
		menuContent.addStyleName(ValoTheme.MENU_PART);
		menuContent.addStyleName("no-vertical-drag-hints");
		menuContent.addStyleName("no-horizontal-drag-hints");
		menuContent.setWidth(null);
		menuContent.setHeight("100%");

		menuContent.addComponent(buildUserMenu());
		menuContent.addComponent(buildMenuItems());

		return menuContent;
	}

	/**
	 * 创建用户信息，展示当前登录的用户
	 * 
	 * @return
	 */
	private Component buildUserMenu() {
		// 创建菜单条
		final MenuBar userMenu = new MenuBar();
		userMenu.addStyleName("user-menu");

		// 获取当前用户
		User user = getCurrentUser();
		VaadinSession.getCurrent().setAttribute(User.class.getName(), user);
		menuItem = userMenu.addItem("", new ThemeResource("img/profile-pic-300px.jpg"), null);
		// 创建二级菜单
		menuItem.addItem("Edit", new Command() {
			@Override
			public void menuSelected(final MenuItem selectedItem) {
				UpdateUserWindow editDataWindow = context.getBean(UpdateUserWindow.class);
				UI.getCurrent().addWindow(editDataWindow);
			}
		});
		// 创建二级菜单
		menuItem.addItem("Logout", new Command() {
			@Override
			public void menuSelected(final MenuItem selectedItem) {
				MainUI.getEventBus().post(new LogoutEvent());
			}
		});
		return userMenu;
	}

	public void initUser() {
		User user = getCurrentUser();
		if (user.getFirstname() != null)
			menuItem.setText(user.getFirstname() + user.getLastname());

		// 同时修改用户的cookie
	}

	/**
	 * 创建菜单项
	 * 
	 * @return
	 */
	private Component buildMenuItems() {
		CssLayout menuItems = new CssLayout();
		menuItems.addStyleName("valo-menuitems");

		for (final ViewType view : ViewType.values()) {
			Component menuItemComponent = new MenuItemButton(view);
			menuItems.addComponent(menuItemComponent);
		}
		return menuItems;

	}

	/**
	 * 菜单子项
	 * 
	 * @author dell9010
	 *
	 */
	public final class MenuItemButton extends Button {

		@SuppressWarnings("unused")
		private final ViewType view;

		public MenuItemButton(final ViewType view) {
			this.view = view;
			setPrimaryStyleName("valo-menu-item");
			setIcon(view.getIcon());
			setCaption(view.getCaption());

			addClickListener(new ClickListener() {
				@Override
				public void buttonClick(final ClickEvent event) {
					UI.getCurrent().getNavigator().navigateTo(view.getViewName());
				}
			});

		}

	}

	private User getCurrentUser() {
		return (User) VaadinSession.getCurrent().getAttribute(User.class.getName());
	}

}
