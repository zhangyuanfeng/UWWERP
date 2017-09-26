package com.bpt.ui.view.manage;

import com.bpt.ui.view.manage.bankaccount.BankAccountManageView;
import com.bpt.ui.view.manage.commodity.CommodityManageView;
import com.bpt.ui.view.manage.credit.CreditManageView;
import com.bpt.ui.view.manage.creditajust.CreditAjustManageView;
import com.bpt.ui.view.manage.group.GroupManageView;
import com.bpt.ui.view.manage.item.ItemManageView;
import com.bpt.ui.view.manage.place.PlaceManageView;
import com.bpt.ui.view.manage.port.PortManageView;
import com.bpt.ui.view.manage.price.PriceManageView;
import com.bpt.ui.view.manage.priceindex.PriceIndexManageView;
import com.bpt.ui.view.manage.pricetemplate.PriceTemplateManageView;
import com.bpt.ui.view.manage.ship.ShipManageView;
/**
 * 管理类型
 * 
 * @author 宋永
 *
 */
public enum ManageType {

	DISTRICT_MANAGE("区域", PlaceManageView.PLACE_MANAGE_VIEW,"管理国家、省份、城市..."),
	PORT_MANAGE("港口", PortManageView.PORT_MANAGE_VIEW,"管理港口..."),
	SHIP_MANAGE("船舶", ShipManageView.SHIP_MANAGE_VIEW, "管理船舶..."),
	PRODUCT_MANAGE("商品", CommodityManageView.COMMODITY_MANAGE_VIEW, "管理商品、扩展字段..."),
	PRICE_MANAGE("价格",PriceManageView.PRICE_MANAGE_VIEW,"管理价格..."),

	PRICE_TEMPLATE("价格模板",PriceTemplateManageView.PRICETEMPLATE_MANAGE_VIEW,"管理价格模版..."),
	MANAGE_GROUP("管理Group", GroupManageView.GROUP_MANAGE_VIEW, "管理参数类型..."),
	MANAGE_ITEM("管理Item", ItemManageView.MANAGE_ITEM, "管理合同类型、货币类型..."),
	CREDITE_MANAGE("管理Bank Credit",CreditManageView.CREDIT_MANAGE_VIEW,"管理银行信用额度.."),
	CREDITE_AJUST_MANAGE("管理Bank Credit Adjust",CreditAjustManageView.CREDIT_AJUST_MANAGE_VIEW,"管理银行临时信用额度.."),
	BANK_ACCOUNT_MANAGE("管理Bank Account",BankAccountManageView.BANK_ACCOUNT_MANAGE_VIEW,"管理银行账户.."),
	PRICE_INDEX_MANAGE("管理Price Index",PriceIndexManageView.PRICE_INDEX_MANAGE_VIEW,"管理价格指数..");
	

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

	private ManageType(final String module, final String viewName, final String description) {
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
