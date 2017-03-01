package com.bpt.ui.view.manage.item.item.create;

import java.util.Date;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import com.bpt.entity.Item;
import com.bpt.entity.ItemGroup;
import com.bpt.entity.User;
import com.bpt.service.ItemGroupService;
import com.bpt.service.ItemService;
import com.constant.StringConstants;
import com.vaadin.server.VaadinSession;

@Component
@Scope("prototype")
public class CreateItemByGroupPresenterImpl implements CreateItemByGroupPresenter {

	private CreateItemByGroupWindow view;

	@Autowired
	private ItemGroupService itemGroupService;
	@Autowired
	private ItemService itemService;

	private Item item;
	private ItemGroup itemGroup;

	public CreateItemByGroupPresenterImpl(CreateItemByGroupWindow view) {
		this.view = view;
	}

	@Override
	public void init() {
//		view.setItemGroupList(itemGroupService.findAll());
		item = new Item();
		view.setItem(item);
	}

	@Override
	public void submit() {
		if (itemService.findByItemGroupAndName(item.getItemGroup(), item.getName()) == null) {
			item.setCreateBy(getCurrentUser());
			item.setCreateTime(new Date());
			item.setUpdateBy(getCurrentUser());
			item.setUpdateTime(new Date());
			
			itemService.save(item);
			view.submitAfter();
		} else {
			view.showError(StringConstants.ITEM_NAME_ALREADY_EXISTS);
			view.submitEnable();
		}
	}

	@Override
	public Item getItem() {
		return this.item;
	}
	
	@Override
	public ItemGroup getItemGroup() {
		return this.itemGroup;
	}
	
	public void initItem(Integer itemGroupId) {
		item = new Item();
		
		itemGroup = itemGroupService.findById(itemGroupId);
		item.setItemGroup(itemGroup);
		
		view.setItem(item);
	}
	
	private User getCurrentUser() {
		return (User) VaadinSession.getCurrent().getAttribute(User.class.getName());
	}
}
