package com.bpt.ui.view.user.edit;

import java.util.List;

import com.bpt.entity.Item;
import com.bpt.entity.User;

public interface EditUserView {
	
	public void init(Integer id);
	
	public void initUser(User user);
	
	public void initRole(List<Item> roleList);
	
	public void submitAfter();
	
	public void showInfo(String info);
	
	public void submitEnable();
}
