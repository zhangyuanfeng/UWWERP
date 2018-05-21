package com.bpt.ui.component;

import java.math.BigDecimal;
import java.sql.Date;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

import com.vaadin.v7.data.Item;
import com.vaadin.v7.data.util.IndexedContainer;

@SuppressWarnings("serial")
public class ErpIndexedContainer extends IndexedContainer {

	private List<String> propertys = new ArrayList<>();

	private boolean isFireItemSetChange = true;

	public ErpIndexedContainer(Map<String, Object> propertyMaps) {
		for (Entry<String, Object> entry : propertyMaps.entrySet()) {
			try {
				addContainerProperty(entry.getKey().toString(), Class.forName(entry.getValue().toString()), null);
				propertys.add(entry.getKey());
			} catch (ClassNotFoundException e) {
				continue;
			}
		}
	}

	@SuppressWarnings("unchecked")
	public void addAll(List<Map<String, Object>> datas) {
		if (datas == null || datas.size() == 0)
			return;

		// 避免每次addItem()都触发更新事件
		isFireItemSetChange = false;

		int i = 0;
		Item item = null;
		for (Map<String, Object> data : datas) {
			item = addItem(i);
			for (String property : propertys) {
				Object value = data.get(property);
				if (value == null)
					continue;

				if (getContainerProperty(i, property) == null)
					continue;

				if (value instanceof Long || value instanceof Double || value instanceof BigDecimal) {
					getContainerProperty(i, property).setValue(new BigDecimal(value.toString()));
				} else if (value instanceof Timestamp) {
					getContainerProperty(i, property).setValue(new Date(((Timestamp) value).getTime()));
				} else if (value instanceof Date) {
					getContainerProperty(i, property).setValue(value);
				} else {
					getContainerProperty(i, property).setValue(value);
				}
			}
			i++;
		}

		// 触发一次
		isFireItemSetChange = true;
		fireItemAdded(size() - 1, i, item);
	}

	/**
	 * 重写避免每次添加都触发事件
	 */
	@Override
	protected void fireItemAdded(int position, Object itemId, Item item) {
		if (isFireItemSetChange) {
			super.fireItemAdded(position, itemId, item);
		}
	}

	/**
	 * 修复当存在过滤条件时数据刷新不显示的bug
	 */
	@Override
    public boolean containsId(Object itemId) {
        // only look at visible items after filtering
        if (itemId == null) {
            return false;
        } else {
        	// return getVisibleItemIds().contains(itemId);
            return getAllItemIds().contains(itemId);
        }
    }

}
