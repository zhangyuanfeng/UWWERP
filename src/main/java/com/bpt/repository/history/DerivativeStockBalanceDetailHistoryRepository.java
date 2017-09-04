package com.bpt.repository.history;

import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.bpt.aop.history.BaseHistoryRepository;
import com.bpt.entity.history.DerivativeStockBalanceDetailHistory;

@Repository
public interface DerivativeStockBalanceDetailHistoryRepository extends BaseHistoryRepository<DerivativeStockBalanceDetailHistory, Integer> {

	@Query(" SELECT count(d.id) from DerivativeStockBalanceDetailHistory d where d.stockBalanceDetailId = ?1 ")
	public Integer countBySourceId(Integer id);

}
