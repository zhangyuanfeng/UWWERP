package com.bpt.repository.history;

import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.bpt.aop.history.BaseHistoryRepository;
import com.bpt.entity.history.DerivativeProductHistory;

@Repository
public interface DerivativeProductHistoryRepository extends BaseHistoryRepository<DerivativeProductHistory, Integer> {

	@Query(" SELECT count(d.id) from DerivativeProductHistory d where d.derivativeProductId = ?1 ")
	public Integer countBySourceId(Integer id);
}
