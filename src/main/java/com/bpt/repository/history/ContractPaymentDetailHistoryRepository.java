package com.bpt.repository.history;

import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.bpt.aop.history.BaseHistoryRepository;
import com.bpt.entity.history.ContractPaymentDetailHistory;

@Repository
public interface ContractPaymentDetailHistoryRepository
		extends BaseHistoryRepository<ContractPaymentDetailHistory, Integer> {

	@Query(" SELECT count(c.id) from ContractPaymentDetailHistory c where c.contractPaymentDetailId = ?1 ")
	public Integer countBySourceId(Integer id);
}
