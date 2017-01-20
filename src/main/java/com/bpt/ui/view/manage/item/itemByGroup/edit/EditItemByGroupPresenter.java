package com.bpt.ui.view.manage.item.itemByGroup.edit;

import com.bpt.entity.Item;

public interface EditItemByGroupPresenter {

	public void save();
	
	public void delete();
	
	public void findOne(Integer id);
	
	public Item getItem();
}
