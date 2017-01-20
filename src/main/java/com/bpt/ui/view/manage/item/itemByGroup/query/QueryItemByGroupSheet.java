package com.bpt.ui.view.manage.item.itemByGroup.query;

import java.util.List;

import com.bpt.entity.Item;

public interface QueryItemByGroupSheet {
	
	public void initItemGroup(Integer itemGroupId);
	
	public void setItemList(List<Item> itemList);
}
