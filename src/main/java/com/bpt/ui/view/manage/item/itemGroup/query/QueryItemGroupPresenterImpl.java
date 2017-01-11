package com.bpt.ui.view.manage.item.itemGroup.query;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import com.bpt.entity.ItemGroup;
import com.bpt.service.ItemGroupService;

@Component
@Scope("prototype")
public class QueryItemGroupPresenterImpl implements QueryItemGroupPresenter {
	@Autowired
	private ItemGroupService itemGroupService;
	private QueryItemGroupSheet itemGroupSheet;

	public List<ItemGroup> findAll() {
		return itemGroupService.findAll();
	}

	public QueryItemGroupPresenterImpl(QueryItemGroupSheet contrySheet) {
		this.itemGroupSheet = contrySheet;
	}

	@Override
	public void queryByCondition(String condition) {
		if (condition.isEmpty()) {//判断查询条件是否为空，为空则全查
			itemGroupSheet.setItemGroupList(itemGroupService.findAll());
		} else {
			itemGroupSheet.setItemGroupList(itemGroupService.queryByCondition(condition));
		}
	}
    
}
