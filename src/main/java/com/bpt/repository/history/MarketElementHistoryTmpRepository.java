package com.bpt.repository.history;

import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.bpt.aop.history.BaseHistoryRepository;
import com.bpt.entity.history.MarketElementTmpHistory;

@Repository
public interface MarketElementHistoryTmpRepository extends BaseHistoryRepository<MarketElementTmpHistory, Integer> {
	@Query(" SELECT count(m.id) from MarketElementTmpHistory m where m.marketElementId = ?1 ")
	public Integer countBySourceId(Integer id);
}
