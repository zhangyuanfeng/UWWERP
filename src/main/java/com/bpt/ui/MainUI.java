package com.bpt.ui;

import java.util.Date;
import java.util.Locale;

import javax.servlet.http.Cookie;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;

import com.bpt.configuration.ApplicationConfiguration;
import com.bpt.configuration.FtpConfiguration;
import com.bpt.entity.User;
import com.bpt.entity.UserLogin;
import com.bpt.service.UserLoginService;
import com.bpt.service.UserService;
import com.bpt.ui.event.LoginEvent;
import com.bpt.ui.event.LogoutEvent;
import com.bpt.ui.page.MainPage;
import com.bpt.ui.page.login.LoginPage;
import com.bpt.util.NotificationUtil;
import com.constant.DisplayConstants;
import com.constant.StringConstants;
import com.google.common.eventbus.EventBus;
import com.google.common.eventbus.Subscribe;
import com.vaadin.annotations.Theme;
import com.vaadin.annotations.Widgetset;
import com.vaadin.server.Page;
import com.vaadin.server.VaadinRequest;
import com.vaadin.server.VaadinService;
import com.vaadin.server.VaadinSession;
import com.vaadin.spring.annotation.SpringUI;
import com.vaadin.spring.navigator.SpringViewProvider;
import com.vaadin.ui.UI;

/**
 * 主窗体，用来加载登录界面或者主界面
 * 
 * @author 宋永
 *
 */
@SuppressWarnings("serial")
@Theme("steward")
@SpringUI(path = "main")
//@Widgetset("com.vaadin.v7.Vaadin7WidgetSet")
public class MainUI extends UI {

	@Autowired
	private UserService userservice;
	@Autowired
	private UserLoginService userLoginservice;
	@Autowired
	private SpringViewProvider provider;
	// 事件总线
	private EventBus eventBus = new EventBus();
	@Autowired
	private ApplicationContext context;
	@Autowired
	private FtpConfiguration ftpConfiguration;
	@Autowired
	private ApplicationConfiguration applicationConfiguration;

	// 读取到用户的cookie
	private LoginEvent event;

	@Override
	protected void init(VaadinRequest request) {
		// 设置页面标题
		getPage().setTitle(applicationConfiguration.getDefaultIntLE().getCompanyCode()+" ERP");

		// 设置语言环境
		setLocale(Locale.CHINA);
		// 设置全屏显示
		setSizeFull();
		// 注册事件监听
		eventBus.register(this);
		// 读取用户的cookies
		event = readCookie(request);
		// 显示界面内容
		updateContent();

	}

	private LoginEvent readCookie(VaadinRequest request) {
		event = new LoginEvent();
		Cookie[] cookies = VaadinService.getCurrentRequest().getCookies();
		if(cookies==null){
			return event;
		}
		for (Cookie cookie : cookies) {
			switch (cookie.getName()) {
			case "erp_info_1":
				event.setAccount(cookie.getValue());
				break;
			case "erp_info_2":
				event.setPassword(cookie.getValue());
				break;
			case "picture":
				event.setPictureURL(cookie.getValue());
				break;
			case "keep":
				event.setKeep(cookie.getValue());
				break;
			default:
				break;
			}
		}
		return event;
	}

	/**
	 * 如果用户已经登录，则显示主界面；否则显示登录界面
	 */
	private void updateContent() {
		// 从Session中试图获取用户信息
		User user = (User) VaadinSession.getCurrent().getAttribute(User.class.getName());
		if (user == null) {
			loadLoginPage();
		} else {
			loadMainPage();
		}
	}

	/**
	 * 登录界面
	 */
	private void loadLoginPage() {
		LoginPage loginPage = context.getBean(LoginPage.class);
		loginPage.init(event);
		setContent(loginPage);
		addStyleName("loginview");

	}

	/**
	 * 主界面
	 */
	private void loadMainPage() {
		// 先移除用于显示登录界面的样式
		removeStyleName("loginview");
		setContent(context.getBean(MainPage.class));
		// 不知道干嘛？
		getNavigator().navigateTo(getNavigator().getState());
	}

	/**
	 * 获取事件处理器
	 * 
	 * @return
	 */
	public static EventBus getEventBus() {
		return ((MainUI) getCurrent()).eventBus;
	}

	/**
	 * 获取视图提供者
	 * 
	 * @return
	 */
	public static SpringViewProvider getProvider() {
		return ((MainUI) getCurrent()).provider;
	}

	/**
	 * 登录事件，如果用户登录成功则将用户信息保存到会话中
	 * 
	 * @param event
	 */
	@Subscribe
	public void userLoginEvent(final LoginEvent event) {
		User user = userservice.findByNameAndPassword(event.getDecodeAccount(), event.getDecodePassword());
		if (user != null) {
			   if(!user.getIsActived()){
				  NotificationUtil.error("This user is not actived");
				  return;
			   }			
			VaadinSession.getCurrent().setAttribute(User.class.getName(), user);
					
			UserLogin userLogin = new UserLogin();
			userLogin.setUser(user);
			userLogin.setLogtime(new Date());
			userLoginservice.save(userLogin);

			if (event.getKeep().equals("Y")) {
				int time = 60 * 60 * 24;
				Cookie account = new Cookie("erp_info_1", event.getAccount());
				account.setMaxAge(time);
				account.setPath("/");
				VaadinService.getCurrentResponse().addCookie(account);

				Cookie password = new Cookie("erp_info_2", event.getPassword());
				password.setMaxAge(time);
				password.setPath("/");
				VaadinService.getCurrentResponse().addCookie(password);

				Cookie picture = new Cookie("picture", user.getPicture());
				picture.setMaxAge(time);
				picture.setPath("/");
				VaadinService.getCurrentResponse().addCookie(picture);

				Cookie keep = new Cookie("keep", event.getKeep());
				keep.setMaxAge(time);
				keep.setPath("/");
				VaadinService.getCurrentResponse().addCookie(keep);
				
				
			}
		}
		updateContent();
	}

	/**
	 * 注销事件，如果用户退出则清除用户会话并刷新刷新界面
	 * 
	 * @param event
	 */
	@Subscribe
	public void userLogoutEvent(final LogoutEvent event) {
		VaadinSession.getCurrent().close();
		Page.getCurrent().reload();
	}

}