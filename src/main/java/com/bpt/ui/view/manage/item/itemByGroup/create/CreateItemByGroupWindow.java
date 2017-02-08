package com.bpt.ui.view.manage.item.itemByGroup.create;

import java.util.List;

import com.bpt.entity.Item;
import com.bpt.entity.ItemGroup;

public interface CreateItemByGroupWindow {
	public void setItemGroupList(List<ItemGroup> itemGroupList);

	public void showError(String info);

	public void setItem(Item item);

	public void submitAfter();
	
	public void initItem(Integer itemGroupId);
	
	public void submitEnable();
}
