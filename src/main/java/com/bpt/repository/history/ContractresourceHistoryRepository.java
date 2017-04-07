package com.bpt.repository.history;

import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.bpt.aop.history.BaseHistoryRepository;
import com.bpt.entity.history.ContractresourceHistory;

@Repository
public interface ContractresourceHistoryRepository extends BaseHistoryRepository<ContractresourceHistory, Integer> {

	@Query(" SELECT count(c.id) from ContractresourceHistory c where c.contractresourceId = ?1 ")
	public Integer countBySourceId(Integer id);
}
