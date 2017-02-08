package com.bpt.ui.view.user.create;

import com.bpt.entity.User;

public interface CreateUserPresenter {
	
	public void init();
	
	public void submit();
	
	public User getUser();
}
