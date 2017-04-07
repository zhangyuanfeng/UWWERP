package com.bpt.repository.history;

import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.bpt.aop.history.BaseHistoryRepository;
import com.bpt.entity.history.PriceTemplateHistory;

@Repository
public interface PriceTemplateHistoryRepository extends BaseHistoryRepository<PriceTemplateHistory, Integer> {
	@Query(" SELECT count(p.id) from PriceTemplateHistory p where p.priceTemplateId = ?1 ")
	public Integer countBySourceId(Integer id);
}
