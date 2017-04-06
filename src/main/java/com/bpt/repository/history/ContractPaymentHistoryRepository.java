package com.bpt.repository.history;

import org.springframework.data.jpa.repository.Query;

import com.bpt.aop.history.BaseHistoryRepository;
import com.bpt.entity.history.ContractPaymentHistory;

public interface ContractPaymentHistoryRepository extends BaseHistoryRepository<ContractPaymentHistory, Integer> {

	@Query(" SELECT count(c.id) from ContractPaymentHistory c where c.contractPaymentId = ?1 ")
	public Integer countBySourceId(Integer id);
}
