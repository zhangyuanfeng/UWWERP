package com.bpt.ui.view.manage.price.query;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import com.bpt.entity.PriceComponentDetail;
import com.bpt.service.PriceComponentDetailService;
import com.bpt.util.KeyDecodeUtil;

@Component
@Scope("prototype")
public class QueryPricePresenterImpl implements QueryPricePresenter {

	private QueryPriceSheet queryPriceSheet;

	@Autowired
	private PriceComponentDetailService priceComponentDetialService;

	public QueryPricePresenterImpl(QueryPriceSheet queryPriceSheet) {
		this.queryPriceSheet = queryPriceSheet;
	}

	@Override
	public void queryByCondition(String condition) {
		// 判断查询条件是否为空，为空则全查
		if (condition.isEmpty()) {
			queryPriceSheet.setPriceList(priceComponentDetialService.findAll());
		} else {
			queryPriceSheet.setPriceList(priceComponentDetialService.queryByCondition(KeyDecodeUtil.decode(condition)));
		}

	}

	public List<PriceComponentDetail> findAll(){
		return priceComponentDetialService.findAll();
		
	}
	
}
