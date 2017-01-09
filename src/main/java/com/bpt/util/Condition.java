package com.bpt.util;

import java.util.ArrayList;
import java.util.List;

public class Condition {

	// 范围类型1：小于等于、2：大于等于、3：在范围之间、4：等于（整形、浮点型）或者包含于（字符型）
	private Integer scopeType;

	// 数据类型1：整形、2：浮点型、3、字符型、4、日期型
	private Integer dataType;

	private List<String> strList = new ArrayList<String>();

	public Integer getScopeType() {
		return scopeType;
	}

	public void setScopeType(Integer scopeType) {
		this.scopeType = scopeType;
	}

	public Integer getDataType() {
		return dataType;
	}

	public void setDataType(Integer dataType) {
		this.dataType = dataType;
	}

	public List<String> getStrList() {
		return strList;
	}

	public void setStrList(List<String> strList) {
		this.strList = strList;
	}

}
