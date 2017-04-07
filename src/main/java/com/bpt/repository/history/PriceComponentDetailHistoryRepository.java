package com.bpt.repository.history;

import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.bpt.aop.history.BaseHistoryRepository;
import com.bpt.entity.history.PriceComponentDetailHistory;

@Repository
public interface PriceComponentDetailHistoryRepository
		extends BaseHistoryRepository<PriceComponentDetailHistory, Integer> {
	@Query(" SELECT count(p.id) from PriceComponentDetailHistory p where p.priceComponentDetailId = ?1 ")
	public Integer countBySourceId(Integer id);
}
