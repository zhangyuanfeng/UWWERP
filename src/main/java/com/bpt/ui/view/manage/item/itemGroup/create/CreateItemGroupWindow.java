package com.bpt.ui.view.manage.item.itemGroup.create;

import com.bpt.entity.ItemGroup;

public interface CreateItemGroupWindow {
	
	public void setCountry(ItemGroup itemGroup);

	public void showError(String info);
	
	public void submitAfter();
	
	public void submitEnable();
}
