package com.bpt.ui.view.manage.item.itemGroup.create;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import com.bpt.entity.ItemGroup;
import com.bpt.service.ItemGroupService;
import com.constant.StringConstants;

@Component
@Scope("prototype")
public class CreateItemGroupPresenterImpl implements CreateItemGroupPresenter {

	@Autowired
	private ItemGroupService itemGroupService;

	private CreateItemGroupWindow view;

	private ItemGroup itemGroup;

	@Override
	public void submit(ItemGroup itemGroup) {// 判断国家是否已存在表中,有则提示
		if (itemGroupService.findByName(itemGroup.getGroupName()) == null) {
			itemGroupService.save(itemGroup);
			view.submitAfter();
		} else {
			view.showError(StringConstants.GROUP_NAME_ALREADY_EXISTS);
			view.submitEnable();
		}
	}

	public CreateItemGroupPresenterImpl(CreateItemGroupWindow view) {
		this.view = view;
	}

	@Override
	public void init() {
		itemGroup = new ItemGroup();
		view.setCountry(itemGroup);
	}

	@Override
	public ItemGroup getItemGroup() {
		return this.itemGroup;
	}
}
