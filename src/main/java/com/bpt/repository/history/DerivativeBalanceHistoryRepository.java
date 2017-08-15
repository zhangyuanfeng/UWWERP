package com.bpt.repository.history;

import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.bpt.aop.history.BaseHistoryRepository;
import com.bpt.entity.history.DerivativeBalanceHistory;

@Repository
public interface DerivativeBalanceHistoryRepository extends BaseHistoryRepository<DerivativeBalanceHistory, Integer> {

	@Query(" SELECT count(d.id) from DerivativeBalanceHistory d where d.derivativeBalanceId = ?1 ")
	public Integer countBySourceId(Integer id);

}
