package com.bpt.repository.history;

import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.bpt.aop.history.BaseHistoryRepository;
import com.bpt.entity.history.ContractCostPriceDetailHistory;

@Repository
public interface ContractCostPriceDetailHistoryRepository extends BaseHistoryRepository<ContractCostPriceDetailHistory, Integer> {
	@Query(" SELECT count(c.id) from ContractCostPriceDetailHistory c where c.ContractCostPriceDetailId = ?1 ")
	public Integer countBySourceId(Integer id);
}
