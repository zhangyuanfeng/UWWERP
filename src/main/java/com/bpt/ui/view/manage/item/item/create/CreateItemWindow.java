package com.bpt.ui.view.manage.item.item.create;

import java.util.List;

import com.bpt.entity.Item;
import com.bpt.entity.ItemGroup;

public interface CreateItemWindow {
	public void setItemGroupList(List<ItemGroup> itemGroupList);

	public void showError(String info);

	public void setItem(Item item);

	public void submitAfter();
}
