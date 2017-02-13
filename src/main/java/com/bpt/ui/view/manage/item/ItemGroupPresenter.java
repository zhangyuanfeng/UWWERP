package com.bpt.ui.view.manage.item;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import com.bpt.entity.ItemGroup;
import com.bpt.service.ItemGroupService;
import com.bpt.ui.view.manage.ManageView;

@Component
@Scope("prototype")
public class ItemGroupPresenter {
	@SuppressWarnings("unused")
	private ManageView manageView;
	
	public ItemGroupPresenter() {

	}
	public ItemGroupPresenter(ManageView manageView) {
		this.manageView = manageView;
	}
	
	@Autowired
	private ItemGroupService itemGroupService;

	public List<ItemGroup> itemGroupList() {
		return itemGroupService.findAll();
	}
}
