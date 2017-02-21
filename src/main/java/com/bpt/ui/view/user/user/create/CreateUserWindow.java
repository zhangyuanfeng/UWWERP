package com.bpt.ui.view.user.user.create;

import java.util.List;

import com.bpt.entity.User;
import com.bpt.entity.UserMemeber;

public interface CreateUserWindow {
	public void showInfo(String info);

	public void setUser(User user);
	
	public void submitAfter();
	
	public void submitEnable();
	
	// 2017-02-17 BE-44
	public void setUserMemeberList(List<UserMemeber> userMemeberList);
}
