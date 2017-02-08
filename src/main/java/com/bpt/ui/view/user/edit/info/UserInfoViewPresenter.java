package com.bpt.ui.view.user.edit.info;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import com.bpt.entity.User;
import com.bpt.service.UserService;

@Component
@Scope("prototype")
public class UserInfoViewPresenter {

	@Autowired
	private UserService userService;

	private UserInfoView userInfoView;

	private User user;

	public UserInfoViewPresenter() {

	}

	public UserInfoViewPresenter(UserInfoView userInfoView) {
		this.userInfoView = userInfoView;
	}

	public void findOne(Integer userId) {
		user = userService.findById(userId);
		
		userInfoView.initUserInfo(user);
	}

	public User getUser() {
		return user;
	}
	
	/**
	 * 更新客户信息
	 */
	public void updateUser() {
		user = userService.findById(user.getId());
		
		userInfoView.initUserInfo(user);
	}
}
