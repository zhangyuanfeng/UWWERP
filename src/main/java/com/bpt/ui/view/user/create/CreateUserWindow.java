package com.bpt.ui.view.user.create;

import java.util.List;

import com.bpt.entity.Item;
import com.bpt.entity.User;

public interface CreateUserWindow {
	public void setRole(List<Item> roleList);

	public void showInfo(String info);

	public void setUser(User item);
	
	public void submitAfter();
	
	public void submitEnable();
}
