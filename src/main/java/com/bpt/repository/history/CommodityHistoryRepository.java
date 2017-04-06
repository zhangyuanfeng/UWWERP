package com.bpt.repository.history;

import org.springframework.data.jpa.repository.Query;

import com.bpt.aop.history.BaseHistoryRepository;
import com.bpt.entity.history.CommodityHistory;

public interface CommodityHistoryRepository extends BaseHistoryRepository<CommodityHistory, Integer> {

	@Query(" SELECT count(c.id) from CommodityHistory c where c.commodityId = ?1 ")
	public Integer countBySourceId(Integer id);
}
