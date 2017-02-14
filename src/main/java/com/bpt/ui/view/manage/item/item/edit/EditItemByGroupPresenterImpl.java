package com.bpt.ui.view.manage.item.item.edit;

import java.util.Date;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import com.bpt.entity.Item;
import com.bpt.entity.User;
import com.bpt.service.CompanyService;
import com.bpt.service.ItemGroupService;
import com.bpt.service.ItemService;
import com.constant.StringConstants;
import com.vaadin.server.VaadinSession;

@Component
@Scope("prototype")
public class EditItemByGroupPresenterImpl implements EditItemByGroupPresenter {

	private Item item;
	private EditItemByGroupView editItemView;

	@Autowired
	private ItemService itemService;
	@Autowired
	private ItemGroupService itemGroupService;
	@Autowired
	private CompanyService companyService;

	public EditItemByGroupPresenterImpl(EditItemByGroupView editItemView) {
		this.editItemView = editItemView;
	}

	public void findOne(Integer id) {
		editItemView.initItemGroupCombox(itemGroupService.findAll());

		item = itemService.findOne(id);
		editItemView.initItem(item);
	}

	public boolean isExist() {
		Item temp = itemService.findByItemGroupAndName(item.getItemGroup(), item.getName());
		;

		if (temp != null && temp.getId() != temp.getId()) {
			return false;
		}

		return true;
	}

	@Override
	public void save() {
		if (isExist()) {
			item.setUpdateBy(getCurrentUser());
			item.setUpdateTime(new Date());
			
			itemService.save(item);
			editItemView.showInfo(StringConstants.EDIT_SUCESSFUL);
		} else {
			editItemView.showInfo(StringConstants.ITEM_NAME_ALREADY_EXISTS);
		}
		editItemView.submitEnable();
	}

	@Override
	public void delete() {
		if (companyService.findByCompanyTypeId(item.getId()).size() > 0) {
			editItemView.showInfo(StringConstants.ITEM_USED_CANNOT_DELETE);
		} else {
			itemService.delete(item);
		}
	}

	@Override
	public Item getItem() {
		return item;
	}
	
	private User getCurrentUser() {
		return (User) VaadinSession.getCurrent().getAttribute(User.class.getName());
	}
}
