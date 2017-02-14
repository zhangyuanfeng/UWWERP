package com.bpt.ui.view.manage.group.group.create;

import com.bpt.entity.ItemGroup;

public interface CreateItemGroupPresenter {

	public void submit(ItemGroup itemGroup);

	public void init();

	public ItemGroup getItemGroup();
}
