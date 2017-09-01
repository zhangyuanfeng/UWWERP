package com.bpt.repository.history;

import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.bpt.aop.history.BaseHistoryRepository;
import com.bpt.entity.history.DerivativeFutureGroupBalanceHistory;

@Repository
public interface DerivativeFutureGroupBalanceHistoryRepository extends BaseHistoryRepository<DerivativeFutureGroupBalanceHistory, Integer> {

	@Query(" SELECT count(d.id) from DerivativeFutureGroupBalanceHistory d where d.futureGroupId = ?1 ")
	public Integer countBySourceId(Integer id);

}
