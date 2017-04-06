package com.bpt.repository.history;

import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.bpt.aop.history.BaseHistoryRepository;
import com.bpt.entity.history.PriceIndexHistory;

@Repository
public interface PriceIndexHistoryRepository extends BaseHistoryRepository<PriceIndexHistory, Integer> {
	@Query(" SELECT count(p.id) from PriceIndexHistory p where p.priceIndexId = ?1 ")
	public Integer countBySourceId(Integer id);
}
