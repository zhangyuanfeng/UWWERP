package com.bpt.ui.view.user.create;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import com.bpt.entity.ItemGroup;
import com.bpt.entity.User;
import com.bpt.service.ItemGroupService;
import com.bpt.service.ItemService;
import com.bpt.service.UserService;
import com.constant.StringConstants;

@Component
@Scope("prototype")
public class CreateUserPresenterImpl implements CreateUserPresenter {

	private User user;
	private CreateUserWindow view;

	@Autowired
	private UserService userService;
	@Autowired
	private ItemGroupService itemGroupService;
	@Autowired
	private ItemService itemService;

	public CreateUserPresenterImpl(CreateUserWindow view) {
		this.view = view;
	}

	@Override
	public void init() {
		ItemGroup itemGroup = itemGroupService.findByName("User Role");
		
		view.setRole(itemService.findByItemGroup(itemGroup));
		
		user = new User();
		
		view.setUser(user);
	}

	@Override
	public void submit() {
		if (userService.findByUserid(user.getUserid()) == null) {
			userService.save(user);
			view.submitAfter();
		} else {
			view.showInfo(StringConstants.USER_ACCOUNT_ALREADY_EXISTS);
			view.submitEnable();
		}
	}

	@Override
	public User getUser() {
		return this.user;
	}
}
