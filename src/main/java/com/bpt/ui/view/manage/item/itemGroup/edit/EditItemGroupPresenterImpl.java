package com.bpt.ui.view.manage.item.itemGroup.edit;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import com.bpt.entity.ItemGroup;
import com.bpt.service.ItemGroupService;
import com.bpt.service.ItemService;
import com.constant.StringConstants;

@Component
@Scope("prototype")
public class EditItemGroupPresenterImpl implements EditItemGroupPresenter {

	private ItemGroup itemGroup;
	
	@Autowired
	private ItemGroupService itemGroupService;
	@Autowired
	private ItemService itemService;
	
	private EditItemGroupView editItemGroupView;

	public void findOne(Integer id) {
		itemGroup = itemGroupService.findById(id);
		editItemGroupView.initItemGroup(itemGroup);
	}

	public EditItemGroupPresenterImpl(EditItemGroupView editItemGroupView) {
		this.editItemGroupView = editItemGroupView;
	}

	@Override
	public void delete() {
		if (itemService.findByItemGroup(itemGroup).size() > 0) {
			editItemGroupView.showInfo(StringConstants.GROUP_USED_CANNOT_DELETE);
		} else {
			itemGroupService.delete(itemGroup);
			editItemGroupView.back();
		}
	}

	public boolean isExist() {
		ItemGroup temp = itemGroupService.findByName(itemGroup.getGroupName());
		
		if (temp != null && temp.getId() != itemGroup.getId()) {
			return false;
		}
			
		return true;
	}

	@Override
	public void save() {
		if (isExist()) {
			itemGroupService.save(itemGroup);
			editItemGroupView.showInfo(StringConstants.EDIT_SUCESSFUL);
		} else {
			editItemGroupView.showInfo(StringConstants.GROUP_NAME_ALREADY_EXISTS);
			editItemGroupView.submitEnable();
		}
	}

	@Override
	public ItemGroup getItemGroup() {
		return itemGroup;
	}
}
