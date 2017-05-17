package com.bpt.repository.history;

import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.bpt.aop.history.BaseHistoryRepository;
import com.bpt.entity.history.ContractCostDetailHistory;

@Repository
public interface ContractCostDetailHistoryRepository extends BaseHistoryRepository<ContractCostDetailHistory, Integer> {
	@Query(" SELECT count(c.id) from ContractCostDetailHistory c where c.contractCostDetailId = ?1 ")
	public Integer countBySourceId(Integer id);
}
