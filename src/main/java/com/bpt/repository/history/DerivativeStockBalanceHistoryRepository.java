package com.bpt.repository.history;

import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.bpt.aop.history.BaseHistoryRepository;
import com.bpt.entity.history.DerivativeStockBalanceHistory;

@Repository
public interface DerivativeStockBalanceHistoryRepository extends BaseHistoryRepository<DerivativeStockBalanceHistory, Integer> {

	@Query(" SELECT count(d.id) from DerivativeStockBalanceHistory d where d.derivativeBalanceId = ?1 ")
	public Integer countBySourceId(Integer id);

}
