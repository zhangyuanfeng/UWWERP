package com.bpt.ui.view.user.user.edit.info;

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

@Component
@Scope("prototype")
public class UserInfoViewPresenter {

	@Autowired
	private UserService userService;
	@Autowired
	private UserMemeberService userMemeberService;
	@Autowired
	private ItemGroupService itemGroupService;
	@Autowired
	private ItemService itemService;
	
	private UserInfoView userInfoView;

	private User user;

	public UserInfoViewPresenter() {

	}

	public UserInfoViewPresenter(UserInfoView userInfoView) {
		this.userInfoView = userInfoView;
	}

	public void findOne(Integer userId) {
		user = userService.findById(userId);
		
		// 2017-02-17 BE-44
		userInfoView.initUserInfo(user, userMemeberService.findByUser(user));
	}

	public User getUser() {
		return user;
	}
	
	/**
	 * 更新客户信息
	 */
	public void updateUser() {
		user = userService.findById(user.getId());
		
		userInfoView.initUserInfo(user, userMemeberService.findByUser(user));
	}
	
	// 2017-02-17 BE-44
	public List<Item> getRoleList() {
		ItemGroup itemGroup = itemGroupService.findByName("User Role");

		return itemService.findByItemGroup(itemGroup);
	}
	
	// 2017-02-17 BE-44
	public void initUserMemeberList() {
		userInfoView.setUserMemeberList(userMemeberService.findByUser(user));
	}
	
	// 2017-02-17 BE-44
	public void deleteUserMemeber(UserMemeber userMemeber) {
		userMemeberService.delete(userMemeber);
	}
}
