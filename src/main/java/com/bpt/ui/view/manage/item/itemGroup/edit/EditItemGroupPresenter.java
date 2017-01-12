package com.bpt.ui.view.manage.item.itemGroup.edit;

import com.bpt.entity.ItemGroup;

public interface EditItemGroupPresenter {

	public void delete();
	
	public void findOne(Integer id);
	
	public void save();
		
	public ItemGroup getItemGroup();
}
