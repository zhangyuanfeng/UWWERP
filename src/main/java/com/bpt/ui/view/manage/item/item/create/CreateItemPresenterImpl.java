package com.bpt.ui.view.manage.item.item.create;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import com.bpt.entity.Item;
import com.bpt.service.ItemGroupService;
import com.bpt.service.ItemService;
import com.constant.StringConstants;

@Component
@Scope("prototype")
public class CreateItemPresenterImpl implements CreateItemPresenter {

	private CreateItemWindow view;

	@Autowired
	private ItemGroupService itemGroupService;
	@Autowired
	private ItemService itemService;

	private Item item;

	public CreateItemPresenterImpl(CreateItemWindow view) {
		this.view = view;
	}

	@Override
	public void init() {
		view.setItemGroupList(itemGroupService.findAll());
		item = new Item();
		view.setItem(item);
	}

	@Override
	public void submit() {
		if (itemService.findByName(item.getName()) == null) {
			itemService.save(item);
			view.submitAfter();
		} else {
			view.showError(StringConstants.ITEM_NAME_ALREADY_EXISTS);
		}
	}

	@Override
	public Item getItem() {
		return this.item;
	}
}
