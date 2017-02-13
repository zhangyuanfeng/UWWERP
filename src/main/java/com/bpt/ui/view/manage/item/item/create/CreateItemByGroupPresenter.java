package com.bpt.ui.view.manage.item.item.create;

import com.bpt.entity.Item;
import com.bpt.entity.ItemGroup;

public interface CreateItemByGroupPresenter {
	
	public void init();
	
	public void submit();
	
	public Item getItem();

	public void initItem(Integer itemGroupId);
	
	public ItemGroup getItemGroup();
}
