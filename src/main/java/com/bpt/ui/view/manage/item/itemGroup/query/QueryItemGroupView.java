package com.bpt.ui.view.manage.item.itemGroup.query;

import java.util.List;

import com.bpt.entity.ItemGroup;
import com.vaadin.navigator.View;

public interface QueryItemGroupView extends View {

	public void setItemGroupList(List<ItemGroup> itemGroupList);
}
