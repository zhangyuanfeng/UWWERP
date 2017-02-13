package com.bpt.ui.view.manage.group.group.edit;

import com.bpt.entity.ItemGroup;

public interface EditItemGroupPresenter {

	public void delete();
	
	public void findOne(Integer id);
	
	public void save();
		
	public ItemGroup getItemGroup();
}
