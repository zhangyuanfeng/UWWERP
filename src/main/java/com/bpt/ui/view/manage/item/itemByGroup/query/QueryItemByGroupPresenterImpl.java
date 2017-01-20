package com.bpt.ui.view.manage.item.itemByGroup.query;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import com.bpt.entity.Item;
import com.bpt.entity.ItemGroup;
import com.bpt.service.ItemGroupService;
import com.bpt.service.ItemService;

@Component
@Scope("prototype")
public class QueryItemByGroupPresenterImpl implements QueryItemByGroupPresenter {

	private ItemGroup itemGroup;
	
	@Autowired
	private ItemService itemService;
	@Autowired
	private ItemGroupService itemGroupService;

	private QueryItemByGroupSheet queryItemSheet;

	public List<Item> findAll() {
		return itemService.findAll();
	}

	public void queryByCondition(ItemGroup itemGroup, String condition) {
		if (condition.isEmpty()) {//判断查询条件是否为空，为空则全查
			queryItemSheet.setItemList(itemService.findByItemGroup(itemGroup));
		} else {
			queryItemSheet.setItemList(itemService.queryByGroupAndCondition(itemGroup.getId(), condition));
		}
	}

	public QueryItemByGroupPresenterImpl(QueryItemByGroupSheet queryItemSheet) {
		this.queryItemSheet = queryItemSheet;
	}
	
	public ItemGroup getItemGroup() {
		return this.itemGroup;
	}
	
	public void initItemGroup(Integer itemGroupId) {
		itemGroup = itemGroupService.findById(itemGroupId);
	}
}
