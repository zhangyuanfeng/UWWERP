package com.bpt.repository.history;

import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.bpt.aop.history.BaseHistoryRepository;
import com.bpt.entity.history.MarketElementHistory;

@Repository
public interface MarketElementHistoryRepository extends BaseHistoryRepository<MarketElementHistory, Integer> {
	@Query(" SELECT count(m.id) from MarketElementHistory m where m.marketElementId = ?1 ")
	public Integer countBySourceId(Integer id);
}
