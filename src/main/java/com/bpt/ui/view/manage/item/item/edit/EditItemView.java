package com.bpt.ui.view.manage.item.item.edit;

import java.util.List;

import com.bpt.entity.Item;
import com.bpt.entity.ItemGroup;

public interface EditItemView {
	
	public void init(Integer id);
	
	public void initItem(Item item, ItemGroup itemGroup);
	
	public void initItemGroupCombox(List<ItemGroup> itemGroupList);
	
	public void  back();
	
	public void showInfo(String info);
}
