package com.bpt.ui.view.manage.commodity.typical.query;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import com.bpt.service.CommodityTypicalValueService;
import com.bpt.util.KeyDecodeUtil;
import com.bpt.util.StringUtils;

@Component
@Scope("prototype")
public class QueryTypicalValuePresenterImpl implements QueryTypicalValuePresenter {

	@Autowired
	private CommodityTypicalValueService typicalValueService;

	private QueryTypicalValueView view;

	public QueryTypicalValuePresenterImpl(QueryTypicalValueView view) {
		this.view = view;
	}

	@Override
	public void queryByCondition(String condition) {

		if (StringUtils.isTrimEmpty(condition)) {
			view.setTypicalValueList(typicalValueService.findAll());
		} else {
			view.setTypicalValueList(typicalValueService.queryByCondition(KeyDecodeUtil.decode(condition)));
		}
	}
}
