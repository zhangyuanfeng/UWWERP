package com.bpt.ui.view.report;

import java.io.Serializable;
import java.util.Set;

/**
 * 下拉筛选
 * @author xushuai
 * 2017年7月27日
 */
@SuppressWarnings("serial")
public class SelectInterval implements Serializable {

	/**
	 * 预留单个输入筛选
	 */
	private final String item;
	/**
	 * 多选
	 */
	private final Set<String> items;

	public SelectInterval(String item, Set<String> items) {
		this.items = items;
		this.item = item;
	}

	public String getItem() {
		return item;
	}

	public Set<String> getItems() {
		return items;
	}

}
