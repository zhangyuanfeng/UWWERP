package com.bpt.ui.menu.user;

import javax.annotation.PostConstruct;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import com.bpt.entity.User;
import com.bpt.service.UserService;
import com.vaadin.server.VaadinSession;

@Component
@Scope("prototype")
public class UpdateUserPresenter {

	@Autowired
	private UserService userService;

	private User user;

	private UpdateUserWindow view;

	public UpdateUserPresenter(UpdateUserWindow view) {
		this.view = view;
	}

	public User getUser() {
		return user;
	}

	public void findOne(Integer id) {
		// 查找单个信息
		user = userService.findById(id);
		view.setUser(user);
	}

	public void submit() {
		userService.save(user);
		VaadinSession.getCurrent().setAttribute(User.class.getName(), user);

	}

	@PostConstruct
	private void init() {
		this.user = getCurrentUser();
		view.setUser(user);
	}

	private User getCurrentUser() {
		return (User) VaadinSession.getCurrent().getAttribute(User.class.getName());
	}
}
