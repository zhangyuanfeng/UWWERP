package com.bpt.ui.view.user.create;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import com.bpt.entity.Item;
import com.bpt.entity.ItemGroup;
import com.bpt.entity.User;
import com.bpt.entity.UserMemeber;
import com.bpt.service.ItemGroupService;
import com.bpt.service.ItemService;
import com.bpt.service.UserMemeberService;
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
	private UserMemeberService userMemeberService;
	@Autowired
	private ItemGroupService itemGroupService;
	@Autowired
	private ItemService itemService;

	public CreateUserPresenterImpl(CreateUserWindow view) {
		this.view = view;
	}

	@Override
	public void init() {
		user = new User();
		
		view.setUser(user);
	}
	
	@Override
	public void submit(List<UserMemeber> userMemebers) {
		if (userService.findByUserid(user.getUserid()) == null) {
			userService.save(user);
			userMemeberService.save(userMemebers);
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
	
	@Override
	public List<Item> getRoleList() {
		ItemGroup itemGroup = itemGroupService.findByName("User Role");
		
		return itemService.findByItemGroup(itemGroup);
	}
	
	// 2017-02-17 BE-44
	public void initUserMemeberList() {
		view.setUserMemeberList(userMemeberService.findByUser(user));
	}
	
	// 2017-02-17 BE-44
	public void deleteUserMemeber(UserMemeber userMemeber) {
		userMemeberService.delete(userMemeber);
		
		
	}
}
