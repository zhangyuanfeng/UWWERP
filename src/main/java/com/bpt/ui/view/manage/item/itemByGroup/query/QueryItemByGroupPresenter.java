package com.bpt.ui.view.manage.item.itemByGroup.query;

import com.bpt.entity.ItemGroup;

public interface QueryItemByGroupPresenter {
	
	public void initItemGroup(Integer itemGroupId);
	
	public void queryByCondition(ItemGroup itemGroup, String condition);
	
	public ItemGroup getItemGroup();
}
