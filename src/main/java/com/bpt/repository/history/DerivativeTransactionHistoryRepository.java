package com.bpt.repository.history;

import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.bpt.aop.history.BaseHistoryRepository;
import com.bpt.entity.history.DerivativeTransactionHistory;

@Repository
public interface DerivativeTransactionHistoryRepository
		extends BaseHistoryRepository<DerivativeTransactionHistory, Integer> {

	@Query(" SELECT count(d.id) from DerivativeTransactionHistory d where d.derivativeTransactionId = ?1 ")
	public Integer countBySourceId(Integer id);
}
