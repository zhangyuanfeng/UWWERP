package com.bpt.repository.history;

import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.bpt.aop.history.BaseHistoryRepository;
import com.bpt.entity.history.ContractEventFileHistory;

@Repository
public interface ContractEventFileHistoryRepository extends BaseHistoryRepository<ContractEventFileHistory, Integer> {
	@Query(" SELECT count(c.id) from ContractEventFileHistory c where c.contractEventFileId = ?1 ")
	public Integer countBySourceId(Integer id);
}
