package com.bpt.ui.view.physical;

import com.bpt.ui.view.physical.Contract.ContractView;

/**
 * Excel类型
 * 
 * @author 宋永
 *
 */
public enum PhysicalType {

//	ELEMENTDATA_HISTORY("指数", ElementDataView.ElementData_VIEW, "历史指数值"),
	TRADEPRICE_HISTORY("Contract", ContractView.CONTRACT_VIEW, "Contract Book");

	/**
	 * 模块
	 */
	private final String module;

	/**
	 * 视图名称
	 */
	private final String viewName;

	/**
	 * 描述
	 */
	private final String description;

	private PhysicalType(String module, String viewName, String description) {
		this.module = module;
		this.viewName = viewName;
		this.description = description;
	}

	public String getModule() {
		return module;
	}

	public String getViewName() {
		return viewName;
	}

	public String getDescription() {
		return description;
	}

}
