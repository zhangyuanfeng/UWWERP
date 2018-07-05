package com.bpt.ui.component;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map.Entry;
import java.util.Set;

import org.apache.commons.lang3.StringUtils;
import org.tepi.filtertable.FilterGenerator;
import org.tepi.filtertable.FilterTable;
import org.tepi.filtertable.numberfilter.NumberFilterPopup;

import com.bpt.ui.view.report.SelectFilterPopup;
import com.bpt.ui.view.report.SelectInterval;
import com.vaadin.server.Sizeable.Unit;
import com.vaadin.v7.data.Container.Filter;
import com.vaadin.v7.data.util.filter.Compare;
import com.vaadin.v7.data.util.filter.Or;
import com.vaadin.v7.data.util.filter.SimpleStringFilter;
import com.vaadin.v7.ui.AbstractField;
import com.vaadin.v7.ui.Field;

@SuppressWarnings({ "serial", "deprecation" })
public class ErpFilterGenerator implements FilterGenerator {

	private HashMap<String, SelectFilterPopup> selectMap = new HashMap<>();
	private List<String> calList = new ArrayList<>();

	public void setSelectFilterColumns(String... columns) {
		selectMap.clear();
		for (String column : columns) {
			selectMap.put(column, null);
		}
	}

	public void setCalFilterColumns(String... columns) {
		calList.clear();
		for (String column : columns) {
			calList.add(column);
		}
	}

	public List<String> getCalList() {
		return calList;
	}

	public HashMap<String, SelectFilterPopup> getSelectMap() {
		return selectMap;
	}

	public void clear() {
		// 初始化
		for (Entry<String, SelectFilterPopup> entry : selectMap.entrySet()) {
			if(entry.getValue()!=null)
				entry.getValue().removeAllItems();
		}
	}

	public void update() {
		for (Entry<String, SelectFilterPopup> entry : selectMap.entrySet()) {
			entry.getValue().update();
		}
	}

	@Override
	public Filter generateFilter(Object propertyId, Object value) {
		if (selectMap.containsKey(propertyId.toString())) {
			if (value != null) {
				String searchItem = ((SelectInterval) value).getItem();
				Set<String> items = ((SelectInterval) value).getItems();
				if (searchItem != null) {
					if (items != null && items.size() > 0) {
						if(items.size() == 1) {
							for (String item : items) {
								if (StringUtils.isEmpty(item)) {
									return new ErpSimpleStringFilter(propertyId, "", true, false);
								}
							}
						}
						
						List<Compare.Equal> equals = new ArrayList<Compare.Equal>();
						for (String item : items) {
							equals.add(new Compare.Equal(propertyId, (String) item));
						}
						
						return new Or(equals.toArray(new Compare.Equal[equals.size()]));
					}
					
					return new SimpleStringFilter(propertyId, searchItem, true, false);
				}
				
				List<Compare.Equal> equals = new ArrayList<Compare.Equal>();
				for (String item : items) {
					equals.add(new Compare.Equal(propertyId, (String) item));
				}
				
				return new Or(equals.toArray(new Compare.Equal[equals.size()]));
			}
		}
		return null;
	}

	@Override
	public Filter generateFilter(Object propertyId, Field<?> originatingField) {
		// TODO Auto-generated method stub
		return null;
	}

	/**
	 * 当点击输入框时，通过此方法返回用于搜索的弹窗
	 */
	@Override
	public AbstractField<?> getCustomFilterComponent(Object propertyId) {
		if (selectMap.containsKey(propertyId.toString())) {

			SelectFilterPopup selectFilterPopup = selectMap.get(propertyId.toString());
			// 如果已经存在，则取存在的；否则新建一个
			if (selectFilterPopup != null)
				return selectFilterPopup;

			selectFilterPopup = new SelectFilterPopup(new FilterTable().getFilterDecorator());
			selectFilterPopup.setWidth(200, Unit.PERCENTAGE);
			selectFilterPopup.setImmediate(true);
			selectMap.put(propertyId.toString(), selectFilterPopup);
			return selectFilterPopup;

		}
		if ("Outstanding".equals(propertyId.toString())) {
			NumberFilterPopup numberFilterPopup = new NumberFilterPopup(new FilterTable().getFilterDecorator());
			numberFilterPopup.setWidth(200, Unit.PERCENTAGE);
			numberFilterPopup.setImmediate(true);
			return numberFilterPopup;
		}

		return null;
	}

	@Override
	public void filterRemoved(Object propertyId) {
		// TODO Auto-generated method stub
	}

	@Override
	public void filterAdded(Object propertyId, Class<? extends Filter> filterType, Object value) {
		// TODO Auto-generated method stub
	}

	@Override
	public Filter filterGeneratorFailed(Exception reason, Object propertyId, Object value) {
		// TODO Auto-generated method stub
		return null;
	}
}
