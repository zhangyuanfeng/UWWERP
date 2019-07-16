package com.bpt.repository.history;

import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.bpt.aop.history.BaseHistoryRepository;
import com.bpt.entity.history.CommodityMarketValueHistory;

@Repository
public interface CommodityMarketValueHistoryRepository
		extends BaseHistoryRepository<CommodityMarketValueHistory, Integer> {

	@Query(" SELECT count(c.id) from CommodityMarketValueHistory c where c.commodityMarketValueId = ?1 ")
	public Integer countBySourceId(Integer id);

}
