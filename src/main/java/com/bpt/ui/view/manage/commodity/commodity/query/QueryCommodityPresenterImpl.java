package com.bpt.ui.view.manage.commodity.commodity.query;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import com.bpt.service.CommodityService;
import com.bpt.util.KeyDecodeUtil;

/**
 * 
 * @author 宋永
 *
 */
@Component
@Scope("prototype")
public class QueryCommodityPresenterImpl implements QueryCommodityPresenter {
	@Autowired
	private CommodityService commodityService;

	private QueryCommodityView view;

	public QueryCommodityPresenterImpl(QueryCommodityView view) {
		this.view = view;
	}

	@Override
	public void queryByCondition(String condition) {
		if (condition.isEmpty()) {//判断查询条件是否为空，为空则全查
			view.setCommodityList(commodityService.findAll());
		} else {
			view.setCommodityList(commodityService.queryByCondition(KeyDecodeUtil.decode(condition)));
		}
	}

}
