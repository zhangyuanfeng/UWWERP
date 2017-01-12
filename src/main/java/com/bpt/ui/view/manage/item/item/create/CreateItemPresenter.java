package com.bpt.ui.view.manage.item.item.create;

import com.bpt.entity.Item;

public interface CreateItemPresenter {
	
	public void init();
	
	public void submit();
	
	public Item getItem();
}
