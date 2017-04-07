package com.bpt.repository.history;

import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.bpt.aop.history.BaseHistoryRepository;
import com.bpt.entity.history.ContractStatusHistory;

@Repository
public interface ContractStatusHistoryRepository extends BaseHistoryRepository<ContractStatusHistory, Integer> {
	@Query(" SELECT count(c.id) from ContractStatusHistory c where c.contractStatusId = ?1 ")
	public Integer countBySourceId(Integer id);
}
