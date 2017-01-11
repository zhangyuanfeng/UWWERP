package com.bpt.ui.view.manage.item.item.query;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import com.bpt.entity.Item;
import com.bpt.service.ItemService;

@Component
@Scope("prototype")
public class QueryItemPresenterImpl implements QueryItemPresenter {

	@Autowired
	private ItemService itemService;

	private QueryItemSheet queryItemSheet;

	public List<Item> findAll() {
		return itemService.findAll();
	}

	public void queryByCondition(String condition) {
		if (condition.isEmpty()) {//判断查询条件是否为空，为空则全查
			queryItemSheet.setItemList(itemService.findAll());
		} else {
			queryItemSheet.setItemList(itemService.queryByCondition(condition));
		}
	}

	public QueryItemPresenterImpl(QueryItemSheet queryItemSheet) {
		this.queryItemSheet = queryItemSheet;
	}
}
