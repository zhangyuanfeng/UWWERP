package com.bpt.ui.view.user.user.edit;

import com.bpt.entity.User;

public interface EditUserPresenter {

	public void save();
	
	public void delete();
	
	public void findOne(Integer id);
	
	public User getUser();
}
