package com.bpt.repository.history;

import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.bpt.aop.history.BaseHistoryRepository;
import com.bpt.entity.history.ContractCostHistory;

@Repository
public interface ContractCostHistoryRepository extends BaseHistoryRepository<ContractCostHistory, Integer> {
	@Query(" SELECT count(c.id) from ContractCostHistory c where c.contractCostId = ?1 ")
	public Integer countBySourceId(Integer id);
}
