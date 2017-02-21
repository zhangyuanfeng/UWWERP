package com.bpt.ui.view.user.user.edit;

import com.bpt.entity.User;

public interface EditUserView {
	
	public void init(Integer id);
	
	public void initUser(User user);
	
	public void submitAfter();
	
	public void showInfo(String info);
	
	public void submitEnable();
}
