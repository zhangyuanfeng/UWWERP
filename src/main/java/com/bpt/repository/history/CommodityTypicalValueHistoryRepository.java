package com.bpt.repository.history;

import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.bpt.aop.history.BaseHistoryRepository;
import com.bpt.entity.history.CommodityTypicalValueHistory;

@Repository
public interface CommodityTypicalValueHistoryRepository
		extends BaseHistoryRepository<CommodityTypicalValueHistory, Integer> {

	@Query(" SELECT count(c.id) from CommodityTypicalValueHistory c where c.commodityTypicalValueId = ?1 ")
	public Integer countBySourceId(Integer id);

}
