package com.bpt.ui.view.manage.item.itemByGroup.edit;

import java.util.List;

import com.bpt.entity.Item;
import com.bpt.entity.ItemGroup;

public interface EditItemByGroupView {
	
	public void init(Integer id);
	
	public void initItem(Item item);
	
	public void initItemGroupCombox(List<ItemGroup> itemGroupList);
	
	public void  back();
	
	public void showInfo(String info);
	
	public void submitEnable();
}
