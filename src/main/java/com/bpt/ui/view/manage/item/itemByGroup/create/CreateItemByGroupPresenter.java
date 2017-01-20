package com.bpt.ui.view.manage.item.itemByGroup.create;

import com.bpt.entity.Item;
import com.bpt.entity.ItemGroup;

public interface CreateItemByGroupPresenter {
	
	public void init();
	
	public void submit();
	
	public Item getItem();

	public void initItemGroup(Integer itemGroupId);
	
	public ItemGroup getItemGroup();
}
