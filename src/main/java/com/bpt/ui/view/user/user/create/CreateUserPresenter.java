package com.bpt.ui.view.user.user.create;

import java.util.List;

import com.bpt.entity.Item;
import com.bpt.entity.User;
import com.bpt.entity.UserMemeber;

public interface CreateUserPresenter {
	
	public void init();
	
	public void submit(List<UserMemeber> userMemebers);
	
	public User getUser();

	// 2017-02-17 BE-44
	public List<Item> getRoleList();
}
