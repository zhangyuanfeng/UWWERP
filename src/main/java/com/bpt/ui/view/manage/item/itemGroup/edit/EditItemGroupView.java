package com.bpt.ui.view.manage.item.itemGroup.edit;

import com.bpt.entity.ItemGroup;

public interface EditItemGroupView {
  
	public void init(Integer id);
	
	public void back();
	
	public void initItemGroup(ItemGroup itemGroup);
	
	public void showInfo(String info);
	
	public void submitEnable();
}
